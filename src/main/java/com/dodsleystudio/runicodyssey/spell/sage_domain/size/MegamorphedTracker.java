package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class MegamorphedTracker {

    private static final Map<UUID, MiningState> SESSIONS = new HashMap<>();

    private static final float SWEEP_DAMAGE_RATIO = 0.75f;
    private static final int BREAKER_ID_STRIDE = 200;
    private static boolean sweeping = false;
    private static boolean areaBreaking = false;
    private static final float PROGRESS_TOLERANCE = 1.0E-4f;

    // === Area mining ===

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        int radius = miningRadius(player);

        // Not megamorphed enough, creative (instant break), or not mining: no session should exist.
        if (radius <= 0 || player.isCreative() || !player.gameMode.isDestroyingBlock) {
            clearSession(player);
            return;
        }

        BlockPos target = player.gameMode.destroyPos;
        MiningState session = SESSIONS.get(player.getUUID());
        if (session == null || !session.center.equals(target)) {
            clearSession(player); // target changed, wipe the old cracks before starting fresh
            session = startSession(player, target, radius);
            SESSIONS.put(player.getUUID(), session);
        }

        ServerLevel level = player.serverLevel();

        session.centerProgress = Math.min(1.0f,
                session.centerProgress + level.getBlockState(target).getDestroyProgress(player, level, target));

        // Drop neighbours that someone else already broke so we never try to break air.
        session.neighbours.entrySet().removeIf(entry -> {
            if (!level.getBlockState(entry.getKey()).isAir()) return false;
            if (entry.getValue().lastStage >= 0) {
                level.destroyBlockProgress(entry.getValue().breakerId, entry.getKey(), -1);
            }
            return true;
        });

        for (Map.Entry<BlockPos, Neighbour> entry : session.neighbours.entrySet()) {
            BlockPos pos = entry.getKey();
            Neighbour neighbour = entry.getValue();

            // Same per-tick figure vanilla uses: already accounts for tool speed, wrong-tool penalty,
            // BreakSpeed event, and the player being airborne or underwater.
            // Capped at 1.0: a finished neighbour waits at the last crack frame until the target breaks.
            neighbour.progress = Math.min(1.0f,
                    neighbour.progress + level.getBlockState(pos).getDestroyProgress(player, level, pos));

            int stage = Math.min((int) (neighbour.progress * 10), 9);
            if (stage != neighbour.lastStage) {
                level.destroyBlockProgress(neighbour.breakerId, pos, stage);
                neighbour.lastStage = stage;
            }
        }
    }

    @SubscribeEvent
    public static void onTargetBreak(BlockEvent.BreakEvent event) {
        if (areaBreaking || !(event.getPlayer() instanceof ServerPlayer player)) return;

        ServerLevel level = player.serverLevel();
        MiningState session = SESSIONS.get(player.getUUID());

        if (session == null) {
            breakInstantly(player, level, event.getPos());
            return;
        }
        if (!session.center.equals(event.getPos())) return;

        // Remove first so the neighbours' own break events can never match this session again.
        SESSIONS.remove(player.getUUID());

        // The server accepts the break one tick of progress ahead of what the session has counted, so the target
        // and every neighbour get that same step added. Identical blocks then always end up exactly level.
        float centerDone = Math.min(1.0f, session.centerProgress
                + level.getBlockState(session.center).getDestroyProgress(player, level, session.center));

        areaBreaking = true;
        try {
            for (Map.Entry<BlockPos, Neighbour> entry : session.neighbours.entrySet()) {
                BlockPos pos = entry.getKey();
                Neighbour neighbour = entry.getValue();

                if (neighbour.lastStage >= 0) {
                    level.destroyBlockProgress(neighbour.breakerId, pos, -1);
                }

                BlockState state = level.getBlockState(pos);
                if (state.isAir()) continue;

                float done = Math.min(1.0f, neighbour.progress + state.getDestroyProgress(player, level, pos));
                if (done >= centerDone - PROGRESS_TOLERANCE) {
                    // Handles harvest rules (wrong tool = no drops), tool durability, and protection checks.
                    player.gameMode.destroyBlock(pos);
                }
            }
        } finally {
            areaBreaking = false;
        }
    }

    // A block that breaks the moment it is hit never starts a mining session, so its neighbours are checked here:
    // any that would also break in a single hit go with it.
    private static void breakInstantly(ServerPlayer player, ServerLevel level, BlockPos center) {
        int radius = miningRadius(player);
        if (radius <= 0 || player.isCreative()) return;

        float centerStep = level.getBlockState(center).getDestroyProgress(player, level, center);
        if (centerStep < 1.0f) return;

        areaBreaking = true;
        try {
            for (BlockPos pos : collectNeighbours(level, center, radius)) {
                BlockState state = level.getBlockState(pos);
                if (state.getDestroyProgress(player, level, pos) >= 1.0f - PROGRESS_TOLERANCE) {
                    player.gameMode.destroyBlock(pos);
                }
            }
        } finally {
            areaBreaking = false;
        }
    }

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {
        if (!SizeProfile.isMegamorphed(event.getEffectInstance())) return;
        if (event.getEntity() instanceof ServerPlayer player) clearSession(player);
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        if (!SizeProfile.isMegamorphed(event.getEffectInstance())) return;
        if (event.getEntity() instanceof ServerPlayer player) clearSession(player);
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clearSession(player);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clearSession(player);
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        // nothing to send, only the stored state to drop.
        SESSIONS.remove(event.getEntity().getUUID());
    }

    private static int miningRadius(ServerPlayer player) {
        SizeProfile profile = SizeProfile.of(player.getEffect(ModSpellEffects.MEGAMORPHED));
        return profile == null ? 0 : profile.miningRadius();
    }

    private static List<BlockPos> collectNeighbours(ServerLevel level, BlockPos center, int radius) {
        List<BlockPos> neighbours = new ArrayList<>();
        for (BlockPos pos : BlockPos.withinManhattan(center, radius, radius, radius)) {
            if (pos.equals(center)) continue;

            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            if (state.getDestroySpeed(level, pos) < 0) continue;  // bedrock, barriers, etc.
            if (level.getBlockEntity(pos) != null) continue;      // chests, spawners, etc.

            neighbours.add(pos.immutable());
        }
        return neighbours;
    }

    private static MiningState startSession(ServerPlayer player, BlockPos center, int radius) {
        MiningState session = new MiningState(center);

        int index = 0;
        for (BlockPos pos : collectNeighbours(player.serverLevel(), center, radius)) {
            // Negative so it can never collide with a real entity's crack id; unique per neighbour.
            int breakerId = -(player.getId() * BREAKER_ID_STRIDE + index + 1);
            session.neighbours.put(pos, new Neighbour(breakerId));
            index++;
        }
        return session;
    }

    private static void clearSession(ServerPlayer player) {
        MiningState session = SESSIONS.remove(player.getUUID());
        if (session == null) return;

        ServerLevel level = player.serverLevel();
        for (Map.Entry<BlockPos, Neighbour> entry : session.neighbours.entrySet()) {
            if (entry.getValue().lastStage >= 0) {
                level.destroyBlockProgress(entry.getValue().breakerId, entry.getKey(), -1);
            }
        }
    }

    // === Sweep attack ===

    @SubscribeEvent
    public static void onAttackSweep(LivingDamageEvent.Post event) {
        if (sweeping) return; // the sweep's own hits must not sweep again

        DamageSource source = event.getSource();
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
        if (!(source.getEntity() instanceof ServerPlayer player)) return;
        if (!player.hasEffect(ModSpellEffects.MEGAMORPHED)) return;

        LivingEntity target = event.getEntity();
        ServerLevel level = player.serverLevel();

        float sweepDamage = 1.0f + SWEEP_DAMAGE_RATIO * event.getNewDamage();
        float sweepKnockback = 0.4f + 0.5f * (float) player.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        double scale = player.getScale();
        double reach = player.entityInteractionRange();
        AABB area = target.getBoundingBox().inflate(scale, 0.25 * scale, scale);

        double yawRad = player.getYRot() * (Math.PI / 180.0);

        sweeping = true;
        try {
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, area)) {
                if (other == player || other == target) continue;
                if (player.isAlliedTo(other)) continue;
                if (other instanceof ArmorStand stand && stand.isMarker()) continue;
                if (other instanceof TamableAnimal pet && pet.isOwnedBy(player)) continue;
                if (player.distanceToSqr(other) >= reach * reach) continue;

                other.knockback(sweepKnockback, Mth.sin((float) yawRad), -Mth.cos((float) yawRad));
                other.hurt(player.damageSources().playerAttack(player), sweepDamage);
            }
        } finally {
            sweeping = false;
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.0f);
        player.sweepAttack();
    }

    // === Session data ===

    private static class MiningState {
        final BlockPos center;
        final Map<BlockPos, Neighbour> neighbours = new HashMap<>();
        float centerProgress;

        MiningState(BlockPos center) { this.center = center; }
    }

    private static class Neighbour {
        final int breakerId;
        float progress;
        int lastStage = -1;

        private Neighbour(int breakerId) {
            this.breakerId = breakerId;
        }
    }
}
