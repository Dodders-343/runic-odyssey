package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import net.minecraft.core.BlockPos;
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
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class FrozenEvents {

    private static final Map<UUID, Vec3> frozenPositions = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide()) { return; }

        if (entity.hasEffect(ModEffects.FROZEN)
                && event.getSource().is(DamageTypes.IN_WALL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }

        if (entity.level().isClientSide()) { return; }

        if (!entity.hasEffect(ModEffects.FROZEN)) {
            frozenPositions.remove(entity.getUUID());
            return;
        }

        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
        }

        Vec3 frozenPos = frozenPositions.computeIfAbsent(entity.getUUID(), id -> entity.position());

        if (entity.position().distanceToSqr(frozenPos) > 0.001) {
            entity.setPos(frozenPos.x, frozenPos.y, frozenPos.z);
        }


        if (isEnclosedInIce(entity)) {
            entity.addEffect(new MobEffectInstance(ModEffects.FROZEN, 100, 0, false, false, false));
        } else {
            entity.removeEffect(ModEffects.FROZEN);
            frozenPositions.remove(entity.getUUID());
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
}
