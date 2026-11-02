package com.dodsleystudio.runicodyssey.spell.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/**
 * Reads blocks only from chunks that are loaded right now. A plain {@code level.getBlockState} on any other chunk
 * makes the server thread wait for that chunk to load, and when it is called from a tick handler the load can never
 * finish, which freezes the whole server.
 */
public final class LoadedChunkUtil {

    private LoadedChunkUtil() {}

    @Nullable
    public static LevelChunk get(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public static boolean isLoaded(ServerLevel level, BlockPos pos) {
        return get(level, pos) != null;
    }

    @Nullable
    public static BlockState getBlockState(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = get(level, pos);
        return chunk != null ? chunk.getBlockState(pos) : null;
    }
}
