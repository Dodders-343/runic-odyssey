package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.common.SphereAoeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class FreezingSphereTracker {

    private static final List<SphereState> active = new ArrayList<>();
    private static int currentTick = 0;

    private static final int ORPHAN_SWEEP_INTERVAL = 20;

    public static void spawnSphere(ServerLevel level, Vec3 origin, double radius, int durationTicks, int freezeIncrement,
                                   @Nullable UUID ownerId) {
        SphereState sphere = SphereState.create(level, origin, radius, freezeIncrement, durationTicks, currentTick, ownerId);
        active.add(sphere);
        freezeWaterInSphere(level, sphere);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        currentTick++;
        if (currentTick % ORPHAN_SWEEP_INTERVAL == 0) {
            restoreOrphanedIce(event);
        }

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

    // Ice no active sphere is holding: left over from a restart, or from a sphere that expired while its chunk was
    // unloaded. It is put back once its chunk is loaded again, never by loading the chunk.
    private static void restoreOrphanedIce(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            SpellIceData data = SpellIceData.get(level);
            Map<BlockPos, BlockState> timed = data.timedSnapshot();
            if (timed.isEmpty()) continue;

            Set<BlockPos> held = new HashSet<>();
            for (SphereState sphere : active) {
                if (sphere.level() == level) {
                    held.addAll(sphere.frozenBlocks().keySet());
                }
            }

            for (Map.Entry<BlockPos, BlockState> entry : timed.entrySet()) {
                if (held.contains(entry.getKey())) continue;

                if (restoreBlock(level, entry.getKey(), entry.getValue())) {
                    data.untrack(entry.getKey());
                }
            }
        }
    }

    private static void tickSphere(ServerLevel level, SphereState sphere) {
        Entity owner = sphere.ownerId() != null ? level.getEntity(sphere.ownerId()) : null;

        for (LivingEntity target : SphereAoeUtil.getLivingEntitiesTouchingSphere(level, sphere.origin(), sphere.radius())) {
            if (target.isSpectator() || target.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) continue;

            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, true, true));

            // Anything the sphere touches is slowed, but only what it mostly contains can freeze solid.
            if (!target.canFreeze() || !isMostlyInside(target, sphere)) continue;

            FrostDomainUtil.applyArtificialFreeze(target, sphere.freezeIncrement());

            if (target.getTicksFrozen() > 100) {
                FrostDomainUtil.encaseInSpellIce(target, owner);
            }
        }
    }

    private static void freezeWaterInSphere(ServerLevel level, SphereState sphere) {
        SpellIceData data = SpellIceData.get(level);

        for (BlockPos pos : SphereAoeUtil.computeSpherePositions(sphere.origin(), sphere.radius())) {
            BlockState current = LoadedChunkUtil.getBlockState(level, pos);
            if (current == null || current.hasBlockEntity() || !current.getFluidState().is(FluidTags.WATER)) continue;

            if (!(current.getBlock() instanceof LiquidBlock)) {
                // Waterlogged structures (stairs, slabs and so on) are left alone; only plants are broken away.
                if (!isWaterPlant(current)) continue;

                level.destroyBlock(pos, true);
                current = LoadedChunkUtil.getBlockState(level, pos);
                if (current == null || !current.getFluidState().is(FluidTags.WATER)) continue;
            }

            sphere.frozenBlocks().put(pos, current);
            data.trackTimed(pos, current);
            level.setBlock(pos, ModBlocks.SPELL_ICE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isWaterPlant(BlockState state) {
        return state.getBlock() instanceof LiquidBlockContainer
                || state.is(BlockTags.CORALS)
                || state.is(BlockTags.WALL_CORALS)
                || state.is(Blocks.SEA_PICKLE)
                || state.is(BlockTags.REPLACEABLE);
    }

    private static boolean isMostlyInside(LivingEntity target, SphereState sphere) {
        return SphereAoeUtil.fractionOfBoxInside(target.getBoundingBox(), sphere.origin(), sphere.radius()) > 0.5;
    }

    private static void restoreFrozenBlocks(ServerLevel level, SphereState sphere) {
        SpellIceData data = SpellIceData.get(level);

        for (Map.Entry<BlockPos, BlockState> entry : sphere.frozenBlocks().entrySet()) {
            if (restoreBlock(level, entry.getKey(), entry.getValue())) {
                data.untrack(entry.getKey());
            }
        }
    }

    private static boolean restoreBlock(ServerLevel level, BlockPos pos, BlockState original) {
        BlockState current = LoadedChunkUtil.getBlockState(level, pos);
        if (current == null) return false;

        if (current.is(ModBlocks.SPELL_ICE.get())) {
            level.setBlock(pos, original, Block.UPDATE_CLIENTS);
        }
        return true;
    }

    private static void spawnAmbientParticles(SphereState sphere) {
        ParticleShapeUtil.ambientSphereAt(sphere.level(), sphere.origin(), sphere.radius(), 10, ParticleTypes.SNOWFLAKE);
        ParticleShapeUtil.ambientSphereAt(sphere.level(), sphere.origin(), sphere.radius(), 10, ParticleTypes.CLOUD);
    }
}