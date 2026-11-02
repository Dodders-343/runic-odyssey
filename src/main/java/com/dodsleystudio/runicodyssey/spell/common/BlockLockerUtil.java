package com.dodsleystudio.runicodyssey.spell.common;

import net.minecraft.core.BlockPos;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** The BlockLocked is used to prevent certain positions from being altered by spells and effects.
 * This is especially useful for preventing duplication exploits regarding spells in the STONE domain.
 */
public class BlockLockerUtil {
    private static final Set<BlockPos> LOCKED = Collections.synchronizedSet(new HashSet<>());

    public static boolean blockIsLocked(BlockPos pos) {
        return LOCKED.contains(pos);
    }

    public static void lockBlock(BlockPos pos) {
        LOCKED.add(pos.immutable());
    }

    public static void unlockBlock(BlockPos pos) {
        LOCKED.remove(pos);
    }
}