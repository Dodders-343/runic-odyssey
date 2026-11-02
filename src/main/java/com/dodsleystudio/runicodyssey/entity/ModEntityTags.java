package com.dodsleystudio.runicodyssey.entity;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class ModEntityTags {
    public static final TagKey<EntityType<?>> BLINDNESS_IMMUNE =
        TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "blindness_immune"));
}