package com.dodsleystudio.runicodyssey.spell.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class SafeSpotUtil {
    private static final int MAX_SEARCH_RADIUS = 16;
    private static final int NETHER_SCAN_TOP = 120;
    private static final int NETHER_SCAN_BOTTOM = 33; // Above the lava sea
    private static final int NEAR_SEARCH_RADIUS = 8;
    private static final int NETHER_CARVE_TOP = 118;
    private static final int NETHER_CARVE_BOTTOM = 40;
    private static final double EDGE = 1.0E-3D;

    private record Chamber(BlockPos feet, List<BlockPos> clear, List<BlockPos> fill) {}

    private SafeSpotUtil() {}

    public static @Nullable BlockPos find(ServerLevel level, LivingEntity entity, int x, int z) {
        EntityDimensions size = entity.getDimensions(Pose.STANDING);

        // The first pass wants a 3x3 open area so a sealed one-block pocket is never picked
        for (boolean spacious : new boolean[]{true, false}) {
            for (int ring = 0; ring <= MAX_SEARCH_RADIUS; ring++) {
                for (int dx = -ring; dx <= ring; dx++) {
                    for (int dz = -ring; dz <= ring; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;

                        BlockPos spot = findInColumn(level, entity, size, x + dx, z + dz, spacious);
                        if (spot != null) return spot;
                    }
                }
            }
        }
        return null;
    }

    public static @Nullable BlockPos findNear(ServerLevel level, LivingEntity entity, BlockPos origin) {
        EntityDimensions size = entity.getDimensions(Pose.STANDING);
        if (isSafe(level, entity, size, origin, false)) return origin;

        for (boolean spacious : new boolean[]{true, false}) {
            for (int radius = 1; radius <= NEAR_SEARCH_RADIUS; radius++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dy = -radius; dy <= radius; dy++) {
                        for (int dz = -radius; dz <= radius; dz++) {
                            if (Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))) != radius) continue;

                            BlockPos spot = origin.offset(dx, dy, dz);
                            if (isSafe(level, entity, size, spot, spacious)) return spot;
                        }
                    }
                }
            }
        }
        return null;
    }

    public static @Nullable BlockPos findOrCarve(ServerLevel level, LivingEntity entity, @Nullable Player actor, int x, int z) {
        BlockPos found = find(level, entity, x, z);
        return found != null ? found : carve(level, entity, actor, x, z);
    }

    private static @Nullable BlockPos carve(ServerLevel level, LivingEntity entity, @Nullable Player actor, int x, int z) {
        EntityDimensions size = entity.getDimensions(Pose.STANDING);
        int radius = Math.max(1, (int) Math.ceil(size.width() / 2.0D));
        int height = Math.max(3, (int) Math.ceil(size.height()) + 1);

        boolean nether = level.dimension() == Level.NETHER;
        int top = nether ? NETHER_CARVE_TOP : surfaceHeight(level, x, z);
        int bottom = nether ? NETHER_CARVE_BOTTOM : top;

        Chamber best = null;
        for (int y = top; y >= bottom; y--) {
            Chamber candidate = planChamber(level, actor, new BlockPos(x, y, z), radius, height);
            if (candidate != null && (best == null || candidate.clear().size() < best.clear().size())) {
                best = candidate;
            }
        }
        if (best == null) return null;

        BlockState material = (nether ? Blocks.NETHERRACK : Blocks.STONE).defaultBlockState();
        for (BlockPos pos : best.clear()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        for (BlockPos pos : best.fill()) {
            level.setBlock(pos, material, 3);
        }

        return isSafe(level, entity, size, best.feet(), false) ? best.feet() : null;
    }

    // Nothing is touched here: a chamber is only returned if every block it needs to change may be changed
    private static @Nullable Chamber planChamber(ServerLevel level, @Nullable Player actor, BlockPos feet, int radius, int height) {
        if (feet.getY() - 1 <= level.getMinBuildHeight() || feet.getY() + height + 1 >= level.getMaxBuildHeight()) return null;

        List<BlockPos> clear = new ArrayList<>();
        List<BlockPos> fill = new ArrayList<>();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = 0; dy < height; dy++) {
                    BlockPos pos = feet.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) continue;
                    if (!state.getFluidState().isEmpty() || !canModify(level, actor, pos, state)) return null;
                    clear.add(pos);
                }

                BlockPos floorPos = feet.offset(dx, -1, dz);
                BlockState floor = level.getBlockState(floorPos);
                if (floor.isFaceSturdy(level, floorPos, Direction.UP) && !isHazard(floor)) continue;
                if (!canModify(level, actor, floorPos, floor)) return null;
                fill.add(floorPos);
            }
        }

        // Fluid just outside the chamber would flow in, so any in the surrounding shell is replaced
        int reach = radius + 1;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                boolean wall = Math.abs(dx) == reach || Math.abs(dz) == reach;
                for (int dy = 0; dy <= height; dy++) {
                    if (!wall && dy < height) continue;

                    BlockPos pos = feet.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.getFluidState().isEmpty()) continue;
                    if (!canModify(level, actor, pos, state)) return null;
                    fill.add(pos);
                }
            }
        }

        return new Chamber(feet, clear, fill);
    }

    private static boolean canModify(ServerLevel level, @Nullable Player actor, BlockPos pos, BlockState state) {
        return state.getDestroySpeed(level, pos) >= 0.0F
                && level.getBlockEntity(pos) == null
                && (actor == null || level.mayInteract(actor, pos));
    }

    private static @Nullable BlockPos findInColumn(ServerLevel level, LivingEntity entity, EntityDimensions size,
                                                   int x, int z, boolean spacious) {
        if (level.dimension() == Level.NETHER) {
            for (int y = NETHER_SCAN_TOP; y >= NETHER_SCAN_BOTTOM; y--) {
                BlockPos feet = new BlockPos(x, y, z);
                if (isSafe(level, entity, size, feet, spacious)) return feet;
            }
            return null;
        }

        BlockPos feet = new BlockPos(x, surfaceHeight(level, x, z), z);
        return isSafe(level, entity, size, feet, spacious) ? feet : null;
    }

    // Level.getHeight answers with the world's bottom for a chunk that isn't loaded, so the chunk is loaded first
    private static int surfaceHeight(ServerLevel level, int x, int z) {
        return level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1;
    }

    private static boolean isSafe(ServerLevel level, LivingEntity entity, EntityDimensions size, BlockPos feet, boolean spacious) {
        if (feet.getY() <= level.getMinBuildHeight() || feet.getY() + size.height() >= level.getMaxBuildHeight()) return false;

        boolean allowWater = isAquatic(entity);
        AABB body = size.makeBoundingBox(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D);
        if (!isSpaceFree(level, entity, body, allowWater)) return false;

        BlockPos groundPos = feet.below();
        BlockState ground = level.getBlockState(groundPos);
        boolean standable = ground.getFluidState().is(FluidTags.WATER)
                || (ground.isFaceSturdy(level, groundPos, Direction.UP) && !isHazard(ground));
        if (!standable) return false;
        if (!spacious) return true;

        AABB room = new AABB(feet.getX() - 1, feet.getY(), feet.getZ() - 1,
                feet.getX() + 2, feet.getY() + Math.max(2.0D, Math.ceil(size.height())), feet.getZ() + 2);
        return isSpaceFree(level, null, room, allowWater);
    }

    // Something that swims, like a Guardian, treats water as open space. Vanilla marks these with a water path cost of 0.
    private static boolean isAquatic(LivingEntity entity) {
        return entity instanceof Mob mob && mob.getPathfindingMalus(PathType.WATER) <= 0.0F;
    }

    private static boolean isSpaceFree(ServerLevel level, @Nullable Entity entity, AABB box, boolean allowWater) {
        if (!level.noCollision(entity, box)) return false;

        BlockPos min = BlockPos.containing(box.minX + EDGE, box.minY + EDGE, box.minZ + EDGE);
        BlockPos max = BlockPos.containing(box.maxX - EDGE, box.maxY - EDGE, box.maxZ - EDGE);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(pos);
            FluidState fluid = state.getFluidState();
            if (isHazard(state) || !fluid.isEmpty() && !(allowWater && fluid.is(FluidTags.WATER))) return false;
        }
        return true;
    }

    private static boolean isHazard(BlockState state) {
        return state.is(BlockTags.FIRE)
                || state.is(BlockTags.CAMPFIRES)
                || state.is(Blocks.MAGMA_BLOCK)
                || state.is(Blocks.CACTUS)
                || state.is(Blocks.COBWEB)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.WITHER_ROSE);
    }
}
