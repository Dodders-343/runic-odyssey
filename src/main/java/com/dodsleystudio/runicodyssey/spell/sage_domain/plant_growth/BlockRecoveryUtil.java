package com.dodsleystudio.runicodyssey.spell.sage_domain.plant_growth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.HashMap;
import java.util.Map;

/**
 * Changes a plant growth sphere makes to ordinary blocks inside it, such as watering farmland and greening old stone.
 * Each method returns whether it changed the block, so the caller can show growth.
 */
public final class BlockRecoveryUtil {

    private static final int MOSSY_ONE_IN = 10; // chance per block, per pulse

    private static final Map<Block, Block> MOSSY_VARIANTS = Map.of(
            Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE,
            Blocks.COBBLESTONE_STAIRS, Blocks.MOSSY_COBBLESTONE_STAIRS,
            Blocks.COBBLESTONE_SLAB, Blocks.MOSSY_COBBLESTONE_SLAB,
            Blocks.COBBLESTONE_WALL, Blocks.MOSSY_COBBLESTONE_WALL,
            Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS,
            Blocks.STONE_BRICK_STAIRS, Blocks.MOSSY_STONE_BRICK_STAIRS,
            Blocks.STONE_BRICK_SLAB, Blocks.MOSSY_STONE_BRICK_SLAB,
            Blocks.STONE_BRICK_WALL, Blocks.MOSSY_STONE_BRICK_WALL);

    private static final int CORAL_REVIVE_ONE_IN = 3; // chance per block, per pulse
    private static final int COARSE_DIRT_ONE_IN = 5; // chance per block, per pulse
    private static final int LILY_PAD_ONE_IN = 20; // chance per open water surface, per pulse
    private static final int PODZOL_SPREAD_ATTEMPTS = 2; // per podzol block, per pulse
    private static final int BONEMEAL_EVENT = 2005;

    private static final Map<Block, Block> LIVE_CORALS = new HashMap<>();

    static {
        // Dead coral has no way back to life in vanilla, so each dead block is paired with its live one by hand
        reviveWith(Blocks.DEAD_TUBE_CORAL_BLOCK, Blocks.TUBE_CORAL_BLOCK, Blocks.DEAD_TUBE_CORAL, Blocks.TUBE_CORAL,
                Blocks.DEAD_TUBE_CORAL_FAN, Blocks.TUBE_CORAL_FAN, Blocks.DEAD_TUBE_CORAL_WALL_FAN, Blocks.TUBE_CORAL_WALL_FAN);
        reviveWith(Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK, Blocks.DEAD_BRAIN_CORAL, Blocks.BRAIN_CORAL,
                Blocks.DEAD_BRAIN_CORAL_FAN, Blocks.BRAIN_CORAL_FAN, Blocks.DEAD_BRAIN_CORAL_WALL_FAN, Blocks.BRAIN_CORAL_WALL_FAN);
        reviveWith(Blocks.DEAD_BUBBLE_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK, Blocks.DEAD_BUBBLE_CORAL, Blocks.BUBBLE_CORAL,
                Blocks.DEAD_BUBBLE_CORAL_FAN, Blocks.BUBBLE_CORAL_FAN, Blocks.DEAD_BUBBLE_CORAL_WALL_FAN, Blocks.BUBBLE_CORAL_WALL_FAN);
        reviveWith(Blocks.DEAD_FIRE_CORAL_BLOCK, Blocks.FIRE_CORAL_BLOCK, Blocks.DEAD_FIRE_CORAL, Blocks.FIRE_CORAL,
                Blocks.DEAD_FIRE_CORAL_FAN, Blocks.FIRE_CORAL_FAN, Blocks.DEAD_FIRE_CORAL_WALL_FAN, Blocks.FIRE_CORAL_WALL_FAN);
        reviveWith(Blocks.DEAD_HORN_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL, Blocks.HORN_CORAL,
                Blocks.DEAD_HORN_CORAL_FAN, Blocks.HORN_CORAL_FAN, Blocks.DEAD_HORN_CORAL_WALL_FAN, Blocks.HORN_CORAL_WALL_FAN);
    }

    private BlockRecoveryUtil() {}

    private static void reviveWith(Block... deadAndLivePairs) {
        for (int i = 0; i < deadAndLivePairs.length; i += 2) {
            LIVE_CORALS.put(deadAndLivePairs[i], deadAndLivePairs[i + 1]);
        }
    }

    public static boolean recover(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        return moistenFarmland(level, pos, state) || mossStone(level, pos, state, random)
                || reviveCoral(level, pos, state, random) || softenCoarseDirt(level, pos, state, random)
                || spreadPodzol(level, pos, state, random) || growLilyPad(level, pos, state, random);
    }

    private static boolean moistenFarmland(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.FARMLAND) || state.getValue(FarmBlock.MOISTURE) >= FarmBlock.MAX_MOISTURE) return false;

        level.setBlock(pos, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_ALL);
        return true;
    }

    private static boolean mossStone(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        Block mossy = MOSSY_VARIANTS.get(state.getBlock());
        if (mossy == null || random.nextInt(MOSSY_ONE_IN) != 0) return false;

        level.setBlock(pos, withSameProperties(mossy.defaultBlockState(), state), Block.UPDATE_ALL);
        return true;
    }

    private static boolean softenCoarseDirt(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (!state.is(Blocks.COARSE_DIRT) || random.nextInt(COARSE_DIRT_ONE_IN) != 0) return false;

        level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
        return true;
    }

    // Lily pads appear on open water: the lily pad's own survival check decides what counts as a valid surface
    private static boolean growLilyPad(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (!state.isAir() || random.nextInt(LILY_PAD_ONE_IN) != 0) return false;

        BlockState lilyPad = Blocks.LILY_PAD.defaultBlockState();
        if (!lilyPad.canSurvive(level, pos)) return false;

        level.setBlock(pos, lilyPad, Block.UPDATE_ALL);
        return true;
    }

    // Vanilla podzol never spreads, so this borrows grass's pattern: it picks nearby spots, a little way up or down,
    // and turns dirt there into podzol if nothing solid covers it. The block itself isn't changed, so false is returned.
    private static boolean spreadPodzol(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (!state.is(Blocks.PODZOL)) return false;

        for (int i = 0; i < PODZOL_SPREAD_ATTEMPTS; i++) {
            BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
            if (!level.isLoaded(target) || !level.getBlockState(target).is(Blocks.DIRT)) continue;

            BlockPos above = target.above();
            if (level.getBlockState(above).isSolidRender(level, above)) continue;

            level.setBlock(target, Blocks.PODZOL.defaultBlockState(), Block.UPDATE_ALL);
            level.levelEvent(BONEMEAL_EVENT, target, 0);
        }
        return false;
    }

    // Live coral dies again out of water, so only coral that is in water gets revived
    private static boolean reviveCoral(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        Block live = LIVE_CORALS.get(state.getBlock());
        if (live == null || random.nextInt(CORAL_REVIVE_ONE_IN) != 0 || !isInWater(level, pos, state)) return false;

        level.setBlock(pos, withSameProperties(live.defaultBlockState(), state), Block.UPDATE_ALL);
        return true;
    }

    // Coral plants and fans are waterlogged; a coral block lives if any side touches water
    private static boolean isInWater(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.getValue(BlockStateProperties.WATERLOGGED);
        }

        for (Direction direction : Direction.values()) {
            if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    // Keeps things like a stair's facing or a wall's connections when one block is swapped for its variant
    private static BlockState withSameProperties(BlockState target, BlockState source) {
        for (Property<?> property : source.getProperties()) {
            if (target.hasProperty(property)) {
                target = copyProperty(target, source, property);
            }
        }
        return target;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState target, BlockState source, Property<T> property) {
        return target.setValue(property, source.getValue(property));
    }
}
