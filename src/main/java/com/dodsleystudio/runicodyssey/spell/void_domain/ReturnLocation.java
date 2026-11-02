package com.dodsleystudio.runicodyssey.spell.void_domain;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record ReturnLocation(ResourceKey<Level> dimension, BlockPos pos, float yRot, float xRot) {
    public static final ReturnLocation EMPTY = new ReturnLocation(Level.OVERWORLD, BlockPos.ZERO, 0, 0);
}
