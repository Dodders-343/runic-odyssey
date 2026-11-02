package com.dodsleystudio.runicodyssey.spell.stone_domain;

import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.Tags;

import java.util.*;

public final class OreScanner {
    private static final int MAX_VEIN_SIZE = 64;

    private record Vein(List<BlockPos> positions, double nearestDistSqr) {}

    public static List<BlockPos> findBestVein(ServerLevel level, BlockPos origin, int radius) {
        Set<BlockPos> visited = new HashSet<>();
        List<BlockPos> best = List.of();
        int bestValue = -1;
        double bestDist = Double.MAX_VALUE;

        int minY = Math.max(level.getMinBuildHeight(), origin.getY() - radius);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, origin.getY() + radius);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int chunkX = (origin.getX() - radius) >> 4; chunkX <= (origin.getX() + radius) >> 4; chunkX++) {
            for (int chunkZ = (origin.getZ() - radius) >> 4; chunkZ <= (origin.getZ() + radius) >> 4; chunkZ++) {
                LevelChunk chunk = LoadedChunkUtil.get(level, new BlockPos(chunkX << 4, 0, chunkZ << 4));
                if (chunk == null) continue; // unloaded chunks are skipped, never loaded for a scan

                int fromX = Math.max(chunkX << 4, origin.getX() - radius);
                int toX = Math.min((chunkX << 4) + 15, origin.getX() + radius);
                int fromZ = Math.max(chunkZ << 4, origin.getZ() - radius);
                int toZ = Math.min((chunkZ << 4) + 15, origin.getZ() + radius);

                for (int x = fromX; x <= toX; x++) {
                    for (int z = fromZ; z <= toZ; z++) {
                        for (int y = minY; y <= maxY; y++) {
                            cursor.set(x, y, z);

                            BlockState state = chunk.getBlockState(cursor);
                            int value = oreValue(state);
                            if (value <= 0 || visited.contains(cursor)) continue;

                            Vein vein = floodFill(level, cursor.immutable(), state.getBlock(), origin, visited);
                            int size = vein.positions().size();

                            boolean better = value > bestValue
                                    || (value == bestValue && size > best.size())
                                    || (value == bestValue && size == best.size() && vein.nearestDistSqr() < bestDist);
                            if (better) {
                                best = vein.positions(); bestValue = value; bestDist = vein.nearestDistSqr();
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    private static Vein floodFill(ServerLevel level, BlockPos start, Block block, BlockPos origin, Set<BlockPos> visited) {
        List<BlockPos> vein = new ArrayList<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        double nearest = Double.MAX_VALUE;
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && vein.size() < MAX_VEIN_SIZE) {
            BlockPos current = queue.poll();
            vein.add(current);
            nearest = Math.min(nearest, current.distSqr(origin));
            // 26 neighbours: vanilla veins connect diagonally
            for (BlockPos n : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                if (visited.contains(n)) continue;
                BlockState neighbour = LoadedChunkUtil.getBlockState(level, n);
                if (neighbour != null && neighbour.is(block)) {
                    BlockPos imm = n.immutable();
                    visited.add(imm);
                    queue.add(imm);
                }
            }
        }

        // Anything queued past the size cap isn't part of this vein, so it must stay free to start another
        visited.removeAll(queue);
        return new Vein(vein, nearest);
    }

    private static int oreValue(BlockState state) {
        if (!state.is(Tags.Blocks.ORES)) return 0;
        Block b = state.getBlock();
        if (b == Blocks.ANCIENT_DEBRIS) return 100;
        if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE) return 90;
        if (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) return 80;
        if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE) return 60;
        if (b == Blocks.LAPIS_ORE || b == Blocks.DEEPSLATE_LAPIS_ORE) return 50;
        if (b == Blocks.REDSTONE_ORE || b == Blocks.DEEPSLATE_REDSTONE_ORE) return 40;
        if (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE) return 30;
        if (b == Blocks.COPPER_ORE || b == Blocks.DEEPSLATE_COPPER_ORE) return 20;
        if (b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE) return 10;
        return 30; // modded or unlisted ores are counted with same value as iron
    }
}