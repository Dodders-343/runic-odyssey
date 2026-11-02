package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.frost_domain.SpellIceData.IceProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class SpellIceTracker {
    private static final int CHECK_INTERVAL = 20;   // re-evaluate once per second, not every tick
    private static final int MELT_THRESHOLD = 300;  // total "thaw points" needed before a block melts

    private static int tickCounter = 0;

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        tickCounter++;
        if (tickCounter % CHECK_INTERVAL != 0) return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            SpellIceData data = SpellIceData.get(level);
            if (data.isEmpty()) continue;

            for (Map.Entry<BlockPos, IceProgress> entry : data.snapshot().entrySet()) {
                BlockPos pos = entry.getKey();
                IceProgress progress = entry.getValue();

                if (progress.timed()) continue;
                BlockState current = LoadedChunkUtil.getBlockState(level, pos);
                if (current == null) continue; // ice in an unloaded chunk waits there rather than loading it

                if (!current.is(ModBlocks.SPELL_ICE.get())) {
                    data.untrack(pos);
                    continue;
                }

                int frozenNeighbors = countFrozenNeighbors(level, pos);
                int exposure = 6 - frozenNeighbors;
                int gain = 3 + (exposure * 6);

                applyThaw(level, data, pos, progress, gain);
            }
        }
    }

    public static void addThaw(ServerLevel level, BlockPos pos, int amount) {
        SpellIceData data = SpellIceData.get(level);
        IceProgress progress = data.get(pos);
        if (progress == null || progress.timed()) return;

        applyThaw(level, data, pos, progress, amount);
    }

    private static void applyThaw(ServerLevel level, SpellIceData data, BlockPos pos, IceProgress progress, int amount) {
        int newThaw = progress.thaw() + amount;
        if (newThaw >= MELT_THRESHOLD) {
            level.setBlockAndUpdate(pos, determineMeltResult(progress.originalState()));
            data.untrack(pos);
        } else {
            data.update(pos, new IceProgress(progress.originalState(), newThaw, false));
        }
    }

    /** Call this once per spell-placed ice block, right before setBlockAndUpdate. */
    public static void trackIce(ServerLevel level, BlockPos pos, BlockState originalState) {
        SpellIceData.get(level).track(pos, originalState);
    }

    public static void untrackIce(ServerLevel level, BlockPos pos) {
        SpellIceData.get(level).untrack(pos);
    }

    public static BlockState getTrackedMeltResult(ServerLevel level, BlockPos pos) {
        IceProgress progress = SpellIceData.get(level).get(pos);
        return progress != null ? determineMeltResult(progress.originalState()) : null;
    }

    private static BlockState determineMeltResult(BlockState originalState) {
        FluidState originalFluid = originalState.getFluidState();

        if (originalFluid.isEmpty()) {
            return originalState;
        }

        if (originalState.getBlock() instanceof LiquidBlock && originalFluid.isSource()) {
            return Blocks.WATER.defaultBlockState();
        }

        if (originalState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return originalState;
        }

        return originalFluid.createLegacyBlock();
    }

    private static int countFrozenNeighbors(ServerLevel level, BlockPos pos) {
        int count = 0;
        for (Direction dir : Direction.values()) {
            BlockState neighbor = LoadedChunkUtil.getBlockState(level, pos.relative(dir));
            if (neighbor != null && neighbor.is(ModBlocks.SPELL_ICE)) count++;
        }
        return count;
    }
}
