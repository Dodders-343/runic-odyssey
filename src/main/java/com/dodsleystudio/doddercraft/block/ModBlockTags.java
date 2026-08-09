package com.dodsleystudio.doddercraft.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModBlockTags {
    public static final TagKey<Block> BENDABLE_EARTH = tag("bendable_earth");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath("doddercraft", name));
    }

}