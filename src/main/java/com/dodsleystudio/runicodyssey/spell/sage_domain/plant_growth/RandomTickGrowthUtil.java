package com.dodsleystudio.runicodyssey.spell.sage_domain.plant_growth;

import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

/**
 * Speeds up plants that bonemeal can't help, by giving them extra random ticks (the same ticks that make them grow
 * on their own). Only the blocks listed here are touched: random ticks also drive things like fire and leaf decay.
 */
public final class RandomTickGrowthUtil {

    // How many random ticks each block gets on every pulse
    private static final Map<Block, Integer> TICKS_PER_PULSE = Map.of(
            Blocks.SUGAR_CANE, 4,
            Blocks.CACTUS, 4,
            Blocks.VINE, 8, // Vines can spread past the sphere's edge, which is intended (abseiling down cliffs)
            // Grass and mycelium use vanilla's own spread onto nearby exposed dirt
            Blocks.GRASS_BLOCK, 2,
            Blocks.MYCELIUM, 2);

    private RandomTickGrowthUtil() {}

    /**
     * Gives the block at {@code pos} its random ticks, if it is one of the listed plants.
     *
     * @return whether the block was one of them, so the caller can show growth
     */
    public static boolean growByRandomTicks(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        Block block = state.getBlock();
        Integer ticks = TICKS_PER_PULSE.get(block);
        if (ticks == null) return false;

        for (int i = 0; i < ticks; i++) {
            if (!state.isRandomlyTicking()) break;

            state.randomTick(level, pos, random);

            // A tick can change the block, and a block that has changed or been unloaded gets no more
            state = LoadedChunkUtil.getBlockState(level, pos);
            if (state == null || !state.is(block)) break;
        }
        return true;
    }
}
