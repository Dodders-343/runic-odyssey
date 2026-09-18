package com.dodsleystudio.doddercraft.entity;

import com.dodsleystudio.doddercraft.Doddercraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class ModEntityTags {
    public static final TagKey<EntityType<?>> BLINDNESS_IMMUNE =
        TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "blindness_immune"));
}