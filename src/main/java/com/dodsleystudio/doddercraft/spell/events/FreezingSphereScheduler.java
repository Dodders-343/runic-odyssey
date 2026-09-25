package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.particle.ParticleShapeUtil;
import com.dodsleystudio.doddercraft.spell.data.SphereState;
import com.dodsleystudio.doddercraft.spell.util.FrostDomainUtil;
import com.dodsleystudio.doddercraft.spell.util.SphereAoeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class FreezingSphereScheduler {

    private static final List<SphereState> active = new ArrayList<>();
    private static int currentTick = 0;

    public static void spawnSphere(ServerLevel level, Vec3 origin, double radius, int durationTicks, int freezeIncrement) {
        SphereState sphere = SphereState.create(level, origin, radius, freezeIncrement, durationTicks, currentTick);
        active.add(sphere);
        freezeWaterInSphere(level, sphere);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        currentTick++;
        if (active.isEmpty()) return;

        Iterator<SphereState> it = active.iterator();
        while (it.hasNext()) {
            SphereState sphere = it.next();

            if (sphere.hasExpired(currentTick)) {
                restoreFrozenBlocks(sphere.level(), sphere);
                it.remove();
                continue;
            }

            tickSphere(sphere.level(), sphere);

            if (currentTick % 3 == 0) {
                spawnAmbientParticles(sphere);
            }
        }
    }

    private static void tickSphere(ServerLevel level, SphereState sphere) {
        for (LivingEntity target : SphereAoeUtil.getLivingEntitiesInSphere(level, sphere.origin(), sphere.radius())) {
            if (!target.canFreeze()) continue;

            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, true, true));
            FrostDomainUtil.applyArtificialFreeze(target, sphere.freezeIncrement());

            if (target.getTicksFrozen() > 100) {
                FrostDomainUtil.encaseInSpellIce(target);
            }
        }
    }

    private static void freezeWaterInSphere(ServerLevel level, SphereState sphere) {
        BlockPos centerPos = BlockPos.containing(sphere.origin());
        int intRadius = (int) Math.ceil(sphere.radius());

        for (BlockPos pos : SphereAoeUtil.computeSpherePositions(centerPos, intRadius)) {
            BlockState current = level.getBlockState(pos);
            if (!current.getFluidState().is(FluidTags.WATER)) continue;

            sphere.frozenBlocks().put(pos, current);
            level.setBlock(pos, ModBlocks.SPELL_ICE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static void restoreFrozenBlocks(ServerLevel level, SphereState sphere) {
        for (Map.Entry<BlockPos, BlockState> entry : sphere.frozenBlocks().entrySet()) {
            if (level.getBlockState(entry.getKey()).is(ModBlocks.SPELL_ICE.get())) {
                level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void spawnAmbientParticles(SphereState sphere) {
        ParticleShapeUtil.ambientSphereAt(sphere.level(), sphere.origin(), sphere.radius(), 10, ParticleTypes.SNOWFLAKE);
        ParticleShapeUtil.ambientSphereAt(sphere.level(), sphere.origin(), sphere.radius(), 10, ParticleTypes.CLOUD);
    }
}