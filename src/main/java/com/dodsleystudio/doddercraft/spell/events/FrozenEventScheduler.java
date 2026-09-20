package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.spell.ModSpellEffects;
import com.dodsleystudio.doddercraft.spell.util.EntityLookupUtil;
import com.dodsleystudio.doddercraft.spell.util.FrostDomainUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class FrozenEventScheduler {
    private static final int FREEZE_INCREMENT_PER_TICK = 4;
    private static final int DAMAGE_INTERVAL = 40;
    private static final float FROZEN_DAMAGE = 1.0F;

    private static final Set<UUID> trackedFrozen = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Vec3> frozenPositions = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> frozenDamageTicks = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        if (event.getEffectInstance().getEffect().value() == ModSpellEffects.FROZEN.get()) {
            trackedFrozen.add(event.getEntity().getUUID());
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

        Iterator<UUID> it = trackedFrozen.iterator();
        while (it.hasNext()) {
            UUID uuid = it.next();
            LivingEntity entity = EntityLookupUtil.resolveLivingEntity(uuid);

            if (entity == null || !entity.isAlive() || !entity.hasEffect(ModSpellEffects.FROZEN)) {
                frozenPositions.remove(uuid);
                frozenDamageTicks.remove(uuid);
                it.remove();
                continue;
            }

            processFrozenEntity(entity);
        }
    }

    private static void processFrozenEntity(LivingEntity entity) {
        if (!entity.hasEffect(ModSpellEffects.FROZEN)) {
            frozenPositions.remove(entity.getUUID());
            return;
        }

        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
        }

        Vec3 frozenPos = frozenPositions.computeIfAbsent(entity.getUUID(), id -> entity.position());

        if (isEnclosedInIce(entity)) {
            FrostDomainUtil.applyArtificialFreeze(entity, FREEZE_INCREMENT_PER_TICK);
            entity.addEffect(new MobEffectInstance(ModSpellEffects.FROZEN, 100, 0, false, false, false));
            applyCustomFrozenDamage(entity);
        } else {
            entity.removeEffect(ModSpellEffects.FROZEN);
            frozenPositions.remove(entity.getUUID());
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
        Level level = entity.level();
        AABB box = entity.getBoundingBox();

        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        // If at least one ice block still overlapping the entity's own bounding box -> still trapped.
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.SPELL_ICE)) {
                return true;
            }
        }
        return false;
    }

    private static void applyCustomFrozenDamage(LivingEntity entity) {
        if (entity.getTicksFrozen() < entity.getTicksRequiredToFreeze()) return;

        int damageTicks = frozenDamageTicks.merge(entity.getUUID(), 1, Integer::sum);
        if (damageTicks >= DAMAGE_INTERVAL) {
            frozenDamageTicks.put(entity.getUUID(), 0);
            entity.hurt(entity.damageSources().freeze(), FROZEN_DAMAGE);
        }
    }
}
