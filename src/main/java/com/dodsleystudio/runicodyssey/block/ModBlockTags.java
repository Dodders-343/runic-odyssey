package com.dodsleystudio.runicodyssey.block;

import com.dodsleystudio.runicodyssey.RunicOdyssey;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModBlockTags {
    public static final TagKey<Block> BENDABLE_EARTH = TagKey.create(
            Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "bendable_earth")
    );

}