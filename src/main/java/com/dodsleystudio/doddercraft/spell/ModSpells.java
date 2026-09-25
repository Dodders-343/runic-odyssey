package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.spell.spells.*;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class ModSpells {
    private static final Map<ResourceLocation, Spell> REGISTRY = new HashMap<>();

    // === SAGE SPELLS ===
    public static final ResourceLocation MEDITATION =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "meditation");
    public static final ResourceLocation PLANT_GROWTH =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "plant_growth");

    // === FLAME SPELLS
    public static final ResourceLocation FIREBALL =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "fireball");
    public static final ResourceLocation LAVA_BUBBLE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "lava_bubble");

    // === FROST SPELLS ===
    public static final ResourceLocation FLASH_FREEZE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "flash_freeze");
    public static final ResourceLocation FREEZING_SPHERE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "freezing_sphere");

    // === STORM SPELLS ===
    public static final ResourceLocation CALL_LIGHTNING =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "call_lightning");
    public static final ResourceLocation WINDWALK =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "windwalk");

    // === VOID SPELLS ===
    public static final ResourceLocation NETHER_SHIFT =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "nether_shift");
    public static final ResourceLocation ENDER_POCKET =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "ender_pocket");

    // === TIDE SPELLS ===
    public static final ResourceLocation AQUAMORPH =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "aquamorph");
    public static final ResourceLocation WATER_BUBBLE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "water_bubble");

    // === STONE SPELLS ===
    public static final ResourceLocation RAISE_WALL =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "raise_wall");
    public static final ResourceLocation TUNNEL_BORE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "tunnel_bore");

    // === SOUL SPELLS ===
    public static final ResourceLocation SIPHON_ESSENCE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "siphon_essence");
    public static final ResourceLocation BLINDNESS =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "blindness");

    public static void bootstrap() {
        REGISTRY.put(MEDITATION, new MeditationSpell());
        REGISTRY.put(PLANT_GROWTH, new PlantGrowthSpell());

        REGISTRY.put(FIREBALL, new FireballSpell());
        REGISTRY.put(LAVA_BUBBLE, new LavaBubbleSpell());

        REGISTRY.put(FLASH_FREEZE, new FlashFreezeSpell());
        REGISTRY.put(FREEZING_SPHERE, new FreezingSphereSpell());

        REGISTRY.put(CALL_LIGHTNING, new CallLightningSpell());
        REGISTRY.put(WINDWALK, new WindwalkSpell());

        REGISTRY.put(NETHER_SHIFT, new NetherShiftSpell());
        REGISTRY.put(ENDER_POCKET, new EnderPocketSpell());

        REGISTRY.put(AQUAMORPH, new AquamorphSpell());
        REGISTRY.put(WATER_BUBBLE, new WaterBubbleSpell());

        REGISTRY.put(RAISE_WALL, new RaiseWallSpell());
        REGISTRY.put(TUNNEL_BORE, new TunnelBoreSpell());

        REGISTRY.put(SIPHON_ESSENCE, new SiphonEssenceSpell());
        REGISTRY.put(BLINDNESS, new BlindnessSpell());
    }

    public static Spell get(ResourceLocation id) {
        return REGISTRY.get(id);
    }
}