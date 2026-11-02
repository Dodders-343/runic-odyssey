package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.common.EntityLookupUtil;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class FrozenTracker {
    private static final int FREEZE_INCREMENT_PER_TICK = 4;
    private static final int DAMAGE_INTERVAL = 40;
    private static final float FROZEN_DAMAGE = 1.0F;
    private static final String OWNER_KEY = "runic_odyssey_frozen_owner";

    private static final class FrozenState {
        @Nullable Vec3 position; // captured on the first processed tick, cleared when the entity escapes
        int damageTicks;
        @Nullable UUID ownerId;
    }

    private static final Map<UUID, FrozenState> trackedFrozen = new ConcurrentHashMap<>();

    public static void setOwner(LivingEntity target, @Nullable UUID ownerId) {
        trackedFrozen.computeIfAbsent(target.getUUID(), id -> new FrozenState()).ownerId = ownerId;

        // Kept on the entity as well, so the credit survives it being saved and loaded.
        if (ownerId != null) {
            target.getPersistentData().putUUID(OWNER_KEY, ownerId);
        } else {
            target.getPersistentData().remove(OWNER_KEY);
        }
    }

    // The Frozen effect is saved with the entity but Added doesn't fire when it is loaded again, so a restart or a
    // chunk reload would otherwise leave it frozen but forgotten.
    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity entity)) return;
        if (!entity.hasEffect(ModSpellEffects.FROZEN)) return;

        FrozenState state = trackedFrozen.computeIfAbsent(entity.getUUID(), id -> new FrozenState());
        if (entity.getPersistentData().hasUUID(OWNER_KEY)) {
            state.ownerId = entity.getPersistentData().getUUID(OWNER_KEY);
        }
    }

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        if (event.getEffectInstance().getEffect().value() == ModSpellEffects.FROZEN.get()) {
            trackedFrozen.computeIfAbsent(event.getEntity().getUUID(), id -> new FrozenState());
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }

        if (isEnclosedInIce(entity) && event.getSource().is(DamageTypes.IN_WALL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (trackedFrozen.isEmpty()) return;

        Iterator<Map.Entry<UUID, FrozenState>> it = trackedFrozen.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, FrozenState> entry = it.next();
            LivingEntity entity = EntityLookupUtil.resolveLivingEntity(entry.getKey());

            if (entity == null || !entity.isAlive() || !entity.hasEffect(ModSpellEffects.FROZEN)) {
                if (entity != null) {
                    entity.getPersistentData().remove(OWNER_KEY);
                }
                it.remove();
                continue;
            }

            processFrozenEntity(entity, entry.getValue());
        }
    }

    private static void processFrozenEntity(LivingEntity entity, FrozenState state) {
        if (!entity.hasEffect(ModSpellEffects.FROZEN)) {
            state.position = null;
            return;
        }

        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
        }

        if (state.position == null) {
            state.position = entity.position();
        }
        Vec3 frozenPos = state.position;

        if (isEnclosedInIce(entity)) {
            FrostDomainUtil.applyArtificialFreeze(entity, FREEZE_INCREMENT_PER_TICK);
            entity.addEffect(new MobEffectInstance(ModSpellEffects.FROZEN, 100, 0, false, false, false));
            applyCustomFrozenDamage(entity, state);
        } else {
            entity.removeEffect(ModSpellEffects.FROZEN);
            state.position = null;
            return;
        }

        entity.setDeltaMovement(Vec3.ZERO);

        if (entity instanceof ServerPlayer player) {
            if (entity.position().distanceToSqr(frozenPos) > 0.001) {
                player.connection.teleport(frozenPos.x, frozenPos.y, frozenPos.z, entity.getYRot(), entity.getXRot());
            }
        } else if (entity.position().distanceToSqr(frozenPos) > 0.001) {
            entity.setPos(frozenPos.x, frozenPos.y, frozenPos.z);
        }
    }

    private static boolean isEnclosedInIce(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return false;
        AABB box = entity.getBoundingBox();

        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        // If at least one ice block still overlapping the entity's own bounding box -> still trapped.
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = LoadedChunkUtil.getBlockState(level, pos);
            if (state != null && state.is(ModBlocks.SPELL_ICE)) {
                return true;
            }
        }
        return false;
    }

    private static DamageSource freezeDamageSource(LivingEntity entity, FrozenState state) {
        Entity owner = state.ownerId != null && entity.level() instanceof ServerLevel level
                ? level.getEntity(state.ownerId)
                : null;
        return FrostDomainUtil.freezeDamageSource(entity, owner);
    }

    private static void applyCustomFrozenDamage(LivingEntity entity, FrozenState state) {
        if (entity.getTicksFrozen() < entity.getTicksRequiredToFreeze()) return;

        state.damageTicks++;
        if (state.damageTicks >= DAMAGE_INTERVAL) {
            state.damageTicks = 0;
            entity.hurt(freezeDamageSource(entity, state), FROZEN_DAMAGE);
        }
    }
}
