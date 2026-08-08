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
    public static final ResourceLocation NETHER_SHIFT =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "nether_shift");
    public static final ResourceLocation ENDER_POCKET =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "ender_pocket");

    public static void bootstrap() {
        REGISTRY.put(PLANT_GROWTH, new PlantGrowthSpell());
        REGISTRY.put(FIREBALL, new FireballSpell());
        REGISTRY.put(NETHER_SHIFT, new NetherShiftSpell());
        REGISTRY.put(ENDER_POCKET, new EnderPocketSpell());
    }

    public static Spell get(ResourceLocation id) {
        return REGISTRY.get(id);
    }
}