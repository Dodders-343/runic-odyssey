package com.dodsleystudio.doddercraft.block.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class SpellIceEventScheduler {
    private record IceProgress(BlockState originalState, int thaw) {}

    private static final int CHECK_INTERVAL = 20;   // re-evaluate once per second, not every tick
    private static final int MELT_THRESHOLD = 300;  // total "thaw points" needed before a block melts

    // Per-level map of tracked ice -> accumulated thaw progress
    private static final Map<ServerLevel, Map<BlockPos, IceProgress>> THAW_PROGRESS = new HashMap<>();
    private static int tickCounter = 0;

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        tickCounter++;
        if (tickCounter % CHECK_INTERVAL != 0) return;

        for (Map.Entry<ServerLevel, Map<BlockPos, IceProgress>> levelEntry : THAW_PROGRESS.entrySet()) {
            ServerLevel level = levelEntry.getKey();
            Map<BlockPos, IceProgress> progressMap = levelEntry.getValue();
            if (progressMap.isEmpty()) continue;

            List<BlockPos> toRemove = new ArrayList<>();

            for (Map.Entry<BlockPos, IceProgress> entry : progressMap.entrySet()) {
                BlockPos pos = entry.getKey();
                IceProgress progress = entry.getValue();

                if (!level.getBlockState(pos).is(ModBlocks.SPELL_ICE.get())) {
                    toRemove.add(pos);
                    continue;
                }

                int frozenNeighbors = countFrozenNeighbors(level, pos);
                int exposure = 6 - frozenNeighbors;
                int gain = 3 + (exposure * 6);

                int newThaw = progress.thaw() + gain;
                if (newThaw >= MELT_THRESHOLD) {
                    level.setBlockAndUpdate(pos, determineMeltResult(progress.originalState()));
                    toRemove.add(pos);
                } else {
                    progressMap.put(pos, new IceProgress(progress.originalState(), newThaw));
                }
            }

            toRemove.forEach(progressMap::remove);
        }
    }

    /** Call this once per spell-placed ice block, right before setBlockAndUpdate. */
    public static void trackIce(ServerLevel level, BlockPos pos, BlockState originalState) {
        THAW_PROGRESS.computeIfAbsent(level, l -> new HashMap<>())
                .putIfAbsent(pos.immutable(), new IceProgress(originalState, 0));
    }

    public static void untrackIce(ServerLevel level, BlockPos pos) {
        Map<BlockPos, IceProgress> progressMap = THAW_PROGRESS.get(level);
        if (progressMap != null) {
            progressMap.remove(pos);
        }
    }

    public static BlockState getTrackedMeltResult(ServerLevel level, BlockPos pos) {
        Map<BlockPos, IceProgress> progressMap = THAW_PROGRESS.get(level);
        if (progressMap == null) return null;

        IceProgress progress = progressMap.get(pos);
        return progress != null ? determineMeltResult(progress.originalState()) : null;
    }

    private static BlockState determineMeltResult(BlockState originalState) {
        FluidState originalFluid = originalState.getFluidState();

        if (originalState.getBlock() instanceof LiquidBlock && originalFluid.isSource()) {
            return Blocks.WATER.defaultBlockState();
        }

        if (originalState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return originalState;
        }

        if (originalFluid.getType().isSame(Fluids.WATER) && !originalFluid.isSource()) {
            return originalFluid.createLegacyBlock();
        }

        // Fallback (e.g. originally air, or anything else non-water) -> melt to a low, partial water level
        return Fluids.WATER.getFlowing(1, false).createLegacyBlock();
    }

    private static int countFrozenNeighbors(ServerLevel level, BlockPos pos) {
        int count = 0;
        for (Direction dir : Direction.values()) {
            if (level.getBlockState(pos.relative(dir)).is(ModBlocks.SPELL_ICE)) count++;
        }
        return count;
    }
}
