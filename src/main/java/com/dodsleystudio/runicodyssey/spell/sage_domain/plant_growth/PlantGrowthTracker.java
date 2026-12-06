package com.dodsleystudio.runicodyssey.spell.sage_domain.plant_growth;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.common.SphereAoeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Keeps each caster's plant growth sphere alive and pulses bonemeal over everything inside it. The block positions
 * are checked afresh on every pulse, so crops planted inside the sphere grow too.
 */
@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class PlantGrowthTracker {

    private static final int BONEMEAL_EVENT = 2005;
    private static final int AMBIENT_PARTICLE_INTERVAL = 3;

    private static final List<PlantGrowthSphere> active = new ArrayList<>();
    private static int currentTick = 0;

    /**
     * Starts a sphere at {@code origin}. A caster only ever has one, so any sphere they already have is ended first.
     */
    public static void spawnSphere(ServerLevel level, Vec3 origin, double radius, int durationTicks, int pulseInterval,
                                   @Nullable UUID ownerId) {
        if (ownerId != null) {
            active.removeIf(sphere -> ownerId.equals(sphere.ownerId()));
        }

        List<BlockPos> positions = new ArrayList<>(SphereAoeUtil.computeSpherePositions(origin, radius));

        active.add(new PlantGrowthSphere(
                level, origin, radius, currentTick, currentTick + durationTicks, Math.max(pulseInterval, 1),
                positions, ownerId));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        currentTick++;

        if (active.isEmpty()) return;

        Iterator<PlantGrowthSphere> it = active.iterator();
        while (it.hasNext()) {
            PlantGrowthSphere sphere = it.next();

            if (sphere.hasExpired(currentTick)) {
                it.remove();
                continue;
            }

            if (sphere.isPulseTick(currentTick)) {
                pulse(sphere);
            }

            if (currentTick % AMBIENT_PARTICLE_INTERVAL == 0) {
                spawnAmbientParticles(sphere);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        active.clear();
    }

    private static void pulse(PlantGrowthSphere sphere) {
        ServerLevel level = sphere.level();
        RandomSource random = level.getRandom();

        Vec3 origin = sphere.origin();
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 0.5F, 1.0F);
        ParticleShapeUtil.ringAt(level, origin, sphere.radius(), 24, ParticleTypes.HAPPY_VILLAGER, 0);

        LivestockTransformUtil.transformLivestock(level, origin, sphere.radius());

        for (BlockPos pos : sphere.positions()) {
            BlockState state = LoadedChunkUtil.getBlockState(level, pos);
            if (state == null || isGrowingPlantSegmentToSkip(level, pos, state)) continue;

            if (BlockRecoveryUtil.recover(level, pos, state, random)) {
                level.levelEvent(BONEMEAL_EVENT, pos, 0);
                continue;
            }

            // Random ticks come first, since plants like grass blocks can take both them and bonemeal
            boolean ticked = RandomTickGrowthUtil.growByRandomTicks(level, pos, state, random);
            if (ticked) {
                state = LoadedChunkUtil.getBlockState(level, pos);
                if (state == null) continue;
            }

            if (state.getBlock() instanceof BonemealableBlock growable
                    && growable.isValidBonemealTarget(level, pos, state)) {

                if (growable.isBonemealSuccess(level, random, pos, state)) {
                    growable.performBonemeal(level, random, pos, state);
                }
                level.levelEvent(BONEMEAL_EVENT, pos, 0);
            } else if (ticked) {
                level.levelEvent(BONEMEAL_EVENT, pos, 0);
            }
        }
    }

    private static void spawnAmbientParticles(PlantGrowthSphere sphere) {
        ParticleShapeUtil.ambientSphereAt(sphere.level(), sphere.origin(), sphere.radius(), 6, ParticleTypes.SPORE_BLOSSOM_AIR);
        ParticleShapeUtil.ambientSphereAt(sphere.level(), sphere.origin(), sphere.radius(), 3, ParticleTypes.HAPPY_VILLAGER);
    }

    // Vines and kelp pass a bonemeal on any of their blocks to their tip, so bonemealing every block would grow the tip
    // once per block. Only the base of each plant is bonemealed (a lone tip is its own base), which keeps the growth
    // at one bonemeal per plant per pulse and lets the plant keep growing after its tip leaves the sphere.
    private static boolean isGrowingPlantSegmentToSkip(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof GrowingPlantBlock)) return false;

        boolean plantAbove = isGrowingPlant(level, pos.above());
        boolean plantBelow = isGrowingPlant(level, pos.below());

        boolean middleOfPlant = plantAbove && plantBelow;
        boolean tipOfPlant = state.getBlock() instanceof GrowingPlantHeadBlock && (plantAbove || plantBelow);
        return middleOfPlant || tipOfPlant;
    }

    private static boolean isGrowingPlant(ServerLevel level, BlockPos pos) {
        BlockState state = LoadedChunkUtil.getBlockState(level, pos);
        return state != null && state.getBlock() instanceof GrowingPlantBlock;
    }
}
