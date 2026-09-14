package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class SpellIceEventScheduler {
    private static final int CHECK_INTERVAL = 20;   // re-evaluate once per second, not every tick
    private static final int MELT_THRESHOLD = 300;  // total "thaw points" needed before a block melts

    // Per-level map of tracked ice -> accumulated thaw progress
    private static final Map<ServerLevel, Map<BlockPos, Integer>> THAW_PROGRESS = new HashMap<>();
    private static int tickCounter = 0;

    /** Call this once per spell-placed ice block, right after setBlockAndUpdate. */
    public static void trackIce(ServerLevel level, BlockPos pos) {
        THAW_PROGRESS.computeIfAbsent(level, l -> new HashMap<>())
                .putIfAbsent(pos.immutable(), 0);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        tickCounter++;
        if (tickCounter % CHECK_INTERVAL != 0) return;

        for (Map.Entry<ServerLevel, Map<BlockPos, Integer>> levelEntry : THAW_PROGRESS.entrySet()) {
            ServerLevel level = levelEntry.getKey();
            Map<BlockPos, Integer> progressMap = levelEntry.getValue();
            if (progressMap.isEmpty()) continue;

            List<BlockPos> toRemove = new ArrayList<>();

            for (Map.Entry<BlockPos, Integer> entry : progressMap.entrySet()) {
                BlockPos pos = entry.getKey();

                // mined, replaced, or already melted elsewhere, stop tracking
                if (!level.getBlockState(pos).is(ModBlocks.SPELL_ICE)) {
                    toRemove.add(pos);
                    continue;
                }

                int frozenNeighbors = countFrozenNeighbors(level, pos);
                int exposure = 6 - frozenNeighbors;  // 0 = buried core, 6 = fully exposed face
                int gain = 3 + (exposure * 6);  // baseline drift + exposure-driven acceleration

                int newProgress = entry.getValue() + gain;
                if (newProgress >= MELT_THRESHOLD) {
                    level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
                    toRemove.add(pos);
                } else {
                    entry.setValue(newProgress);
                }
            }

            toRemove.forEach(progressMap::remove);
        }
    }

    private static int countFrozenNeighbors(ServerLevel level, BlockPos pos) {
        int count = 0;
        for (Direction dir : Direction.values()) {
            if (level.getBlockState(pos.relative(dir)).is(ModBlocks.SPELL_ICE)) count++;
        }
        return count;
    }
}
