package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class MegamorphedTracker {

    private static final Map<UUID, MiningState> SESSIONS = new HashMap<>();

    private static final int BREAKER_ID_STRIDE = 200;
    private static boolean areaBreaking = false;
    private static final float PROGRESS_TOLERANCE = 1.0E-4f;

    // === Area mining ===

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        SizeProfile profile = areaMiningProfile(player);

        // Can't area-mine right now, or not mining: no session should exist.
        if (profile == null || !player.gameMode.isDestroyingBlock) {
            clearSession(player);
            return;
        }

        BlockPos target = player.gameMode.destroyPos;
        MiningState session = SESSIONS.get(player.getUUID());
        if (session == null || !session.center.equals(target)) {
            clearSession(player); // target changed, wipe the old cracks before starting fresh
            session = startSession(player, target, profile);
            SESSIONS.put(player.getUUID(), session);
        }

        ServerLevel level = player.serverLevel();

        session.centerProgress = Math.min(1.0f,
                session.centerProgress + level.getBlockState(target).getDestroyProgress(player, level, target));

        // Drop neighbours that someone else already broke so we never try to break air. The gap they leave still
        // joins the blocks beyond them to the crater.
        Set<BlockPos> openAir = session.openAir;
        session.neighbours.entrySet().removeIf(entry -> {
            if (!level.getBlockState(entry.getKey()).isAir()) return false;
            if (entry.getValue().lastStage >= 0) {
                level.destroyBlockProgress(entry.getValue().breakerId, entry.getKey(), -1);
            }
            openAir.add(entry.getKey());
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

        // Neighbours are stored nearest first, so each one's inward faces are settled before it is checked. One that
        // fell behind, like an ore among stone, stays and cuts off anything that only joined the crater through it.
        Set<BlockPos> open = new HashSet<>(session.openAir);
        open.add(session.center);

        areaBreaking = true;
        try {
            for (Map.Entry<BlockPos, Neighbour> entry : session.neighbours.entrySet()) {
                BlockPos pos = entry.getKey();
                Neighbour neighbour = entry.getValue();

                if (neighbour.lastStage >= 0) {
                    level.destroyBlockProgress(neighbour.breakerId, pos, -1);
                }

                BlockState state = level.getBlockState(pos);
                if (state.isAir()) {
                    open.add(pos);
                    continue;
                }

                float done = Math.min(1.0f, neighbour.progress + state.getDestroyProgress(player, level, pos));
                // destroyBlock handles harvest rules (wrong tool = no drops), tool durability, and protection checks.
                if (done >= centerDone - PROGRESS_TOLERANCE && touchesOpen(open, pos) && player.gameMode.destroyBlock(pos)) {
                    open.add(pos);
                }
            }
        } finally {
            areaBreaking = false;
        }
    }

    // A block that breaks the moment it is hit never starts a mining session, so its neighbours are checked here:
    // any that would also break in a single hit go with it.
    private static void breakInstantly(ServerPlayer player, ServerLevel level, BlockPos center) {
        SizeProfile profile = areaMiningProfile(player);
        if (profile == null) return;

        float centerStep = level.getBlockState(center).getDestroyProgress(player, level, center);
        if (centerStep < 1.0f) return;

        Crater crater = planCrater(level, center, profile);
        Set<BlockPos> open = new HashSet<>(crater.openAir());
        open.add(center);

        areaBreaking = true;
        try {
            for (BlockPos pos : crater.blocks()) {
                BlockState state = level.getBlockState(pos);
                if (state.getDestroyProgress(player, level, pos) >= 1.0f - PROGRESS_TOLERANCE
                        && touchesOpen(open, pos) && player.gameMode.destroyBlock(pos)) {
                    open.add(pos);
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

    // Null when the player can't area-mine: not Megamorphed enough, sneaking (mines a single block, like vanilla),
    // or in creative (breaks instantly anyway)
    @Nullable
    private static SizeProfile areaMiningProfile(ServerPlayer player) {
        SizeProfile profile = SizeProfile.of(player.getEffect(ModSpellEffects.MEGAMORPHED));
        if (profile == null || profile.miningRadius() <= 0) return null;
        if (player.isShiftKeyDown() || player.isCreative()) return null;
        return profile;
    }

    // A cube around the target. Everything inside its outer shell breaks, and each outer shell block breaks by chance,
    // roughening the edge. A block is only chosen if one of its faces touches the crater: the target, a block already
    // chosen, or air already joined to them. Working nearest first means a block's inward neighbours are always
    // decided before it is.
    private static Crater planCrater(ServerLevel level, BlockPos center, SizeProfile profile) {
        int radius = profile.miningRadius();
        RandomSource random = level.getRandom();

        List<BlockPos> cube = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (!pos.equals(center)) cube.add(pos.immutable());
        }
        cube.sort(Comparator.comparingInt(pos -> pos.distManhattan(center)));

        Set<BlockPos> open = new HashSet<>();
        open.add(center);
        List<BlockPos> blocks = new ArrayList<>();
        Set<BlockPos> openAir = new HashSet<>();

        for (BlockPos pos : cube) {
            if (!touchesOpen(open, pos)) continue;
            boolean outerShell = chessboardDistance(pos, center) == radius;

            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                // Existing gaps inside the cube are part of the crater; ones on the outer shell are left outside it
                if (!outerShell) {
                    open.add(pos);
                    openAir.add(pos);
                }
                continue;
            }
            if (state.getDestroySpeed(level, pos) < 0) continue;  // bedrock, barriers, etc.
            if (level.getBlockEntity(pos) != null) continue;      // chests, spawners, etc.
            if (outerShell && random.nextFloat() >= profile.outerBreakChance()) continue;

            open.add(pos);
            blocks.add(pos);
        }
        return new Crater(blocks, openAir);
    }

    private static boolean touchesOpen(Set<BlockPos> open, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (open.contains(pos.relative(direction))) return true;
        }
        return false;
    }

    private static int chessboardDistance(BlockPos a, BlockPos b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.max(Math.abs(a.getY() - b.getY()), Math.abs(a.getZ() - b.getZ())));
    }

    private static MiningState startSession(ServerPlayer player, BlockPos center, SizeProfile profile) {
        MiningState session = new MiningState(center);

        Crater crater = planCrater(player.serverLevel(), center, profile);
        session.openAir.addAll(crater.openAir());

        int index = 0;
        for (BlockPos pos : crater.blocks()) {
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

    // === Session data ===

    private static class MiningState {
        final BlockPos center;
        final Map<BlockPos, Neighbour> neighbours = new LinkedHashMap<>(); // nearest first, as planned
        final Set<BlockPos> openAir = new HashSet<>();
        float centerProgress;

        MiningState(BlockPos center) { this.center = center; }
    }

    private record Crater(List<BlockPos> blocks, Set<BlockPos> openAir) {}

    private static class Neighbour {
        final int breakerId;
        float progress;
        int lastStage = -1;

        private Neighbour(int breakerId) {
            this.breakerId = breakerId;
        }
    }
}
