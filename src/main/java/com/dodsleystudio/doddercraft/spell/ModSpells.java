package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.spell.spells.*;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class ModSpells {
    private static final Map<ResourceLocation, Spell> REGISTRY = new HashMap<>();

    // === SAGE SPELLS ===
    public static final ResourceLocation PLANT_GROWTH =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "plant_growth");

    // === FLAME SPELLS
    public static final ResourceLocation FIREBALL =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "fireball");

    // === FROST SPELLS ===
    public static final ResourceLocation FLASH_FREEZE =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "flash_freeze");

    // === STORM SPELLS ===
    public static final ResourceLocation CALL_LIGHTNING =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "call_lightning");

    // === VOID SPELLS ===
    public static final ResourceLocation NETHER_SHIFT =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "nether_shift");
    public static final ResourceLocation ENDER_POCKET =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "ender_pocket");

    // === TIDE SPELLS ===
    public static final ResourceLocation AQUAMORPH =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "aquamorph");

    // === STONE SPELLS ===
    public static final ResourceLocation RAISE_WALL =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "raise_wall");

    // === SOUL SPELLS ===
    public static final ResourceLocation SIPHON_ESSENCE =
            ResourceLocation.fromNamespaceAndPath("doddercraft", "siphon_essence");

    public static void bootstrap() {
        REGISTRY.put(PLANT_GROWTH, new PlantGrowthSpell());
        REGISTRY.put(FIREBALL, new FireballSpell());
        REGISTRY.put(FLASH_FREEZE, new FlashFreezeSpell());
        REGISTRY.put(CALL_LIGHTNING, new CallLightningSpell());
        REGISTRY.put(NETHER_SHIFT, new NetherShiftSpell());
        REGISTRY.put(ENDER_POCKET, new EnderPocketSpell());
        REGISTRY.put(AQUAMORPH, new AquamorphSpell());
        REGISTRY.put(RAISE_WALL, new RaiseWallSpell());
        REGISTRY.put(SIPHON_ESSENCE, new SiphonEssenceSpell());
    }

    public static Spell get(ResourceLocation id) {
        return REGISTRY.get(id);
    }
}