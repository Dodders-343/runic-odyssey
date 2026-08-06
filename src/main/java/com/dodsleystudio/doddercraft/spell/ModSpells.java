package com.dodsleystudio.doddercraft.spell;

import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class ModSpells {
    private static final Map<ResourceLocation, Spell> REGISTRY = new HashMap<>();

    public static final ResourceLocation PLANT_GROWTH =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "plant_growth");

    public static void bootstrap() {
        REGISTRY.put(PLANT_GROWTH, new PlantGrowthSpell());
    }

    public static Spell get(ResourceLocation id) {
        return REGISTRY.get(id);
    }
}