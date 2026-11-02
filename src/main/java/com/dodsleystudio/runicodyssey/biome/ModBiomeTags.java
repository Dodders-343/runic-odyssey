package com.dodsleystudio.runicodyssey.biome;

import com.dodsleystudio.runicodyssey.RunicOdyssey;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class ModBiomeTags {
    public static final TagKey<Biome> FROST_DOMAIN_UNLOCKABLE = TagKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "frost_domain_unlockable")
    );

}