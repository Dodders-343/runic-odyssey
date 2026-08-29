package com.dodsleystudio.doddercraft.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class ModBiomeTags {
    public static final TagKey<Biome> FROST_DOMAIN_UNLOCKABLE = TagKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("doddercraft", "frost_domain_unlockable")
    );

}