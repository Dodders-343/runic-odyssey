package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.spell.spells.*;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class ModSpells {
    private static final Map<ResourceLocation, Spell> REGISTRY = new HashMap<>();

    public static final ResourceLocation PLANT_GROWTH =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "plant_growth");
    public static final ResourceLocation FIREBALL =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "fireball");

    public static final ResourceLocation PLANE_SHIFT =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "plane_shift");

    public static void bootstrap() {
        REGISTRY.put(PLANT_GROWTH, new PlantGrowthSpell());
        REGISTRY.put(FIREBALL, new FireballSpell());
        REGISTRY.put(PLANE_SHIFT, new PlaneShiftSpell());
    }

    public static Spell get(ResourceLocation id) {
        return REGISTRY.get(id);
    }
}