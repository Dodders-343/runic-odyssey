package com.dodsleystudio.runicodyssey.spell.registry;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.flame_domain.FlashIgniteSpell;
import com.dodsleystudio.runicodyssey.spell.sculk_domain.SonicBoomSpell;
import com.dodsleystudio.runicodyssey.spell.stone_domain.FangsSpell;
import com.dodsleystudio.runicodyssey.spell.stone_domain.OregurySpell;
import com.dodsleystudio.runicodyssey.spell.void_domain.DimensionDoorSpell;
import com.dodsleystudio.runicodyssey.spell.void_domain.DragonsBreathSpell;
import com.dodsleystudio.runicodyssey.spell.flame_domain.FireballSpell;
import com.dodsleystudio.runicodyssey.spell.flame_domain.LavaBubbleSpell;
import com.dodsleystudio.runicodyssey.spell.flame_domain.TrailblazeSpell;
import com.dodsleystudio.runicodyssey.spell.frost_domain.FlashFreezeSpell;
import com.dodsleystudio.runicodyssey.spell.frost_domain.FreezingSphereSpell;
import com.dodsleystudio.runicodyssey.spell.frost_domain.IceBridgeSpell;
import com.dodsleystudio.runicodyssey.spell.frost_domain.SummonSnowGolemsSpell;
import com.dodsleystudio.runicodyssey.spell.sage_domain.MeditationSpell;
import com.dodsleystudio.runicodyssey.spell.sage_domain.MegamorphSpell;
import com.dodsleystudio.runicodyssey.spell.sage_domain.MinimorphSpell;
import com.dodsleystudio.runicodyssey.spell.sage_domain.PlantGrowthSpell;
import com.dodsleystudio.runicodyssey.spell.sculk_domain.BlindnessSpell;
import com.dodsleystudio.runicodyssey.spell.sculk_domain.SiphonEssenceSpell;
import com.dodsleystudio.runicodyssey.spell.stone_domain.RaiseWallSpell;
import com.dodsleystudio.runicodyssey.spell.stone_domain.TunnelBoreSpell;
import com.dodsleystudio.runicodyssey.spell.storm_domain.CallLightningSpell;
import com.dodsleystudio.runicodyssey.spell.storm_domain.ControlWeatherSpell;
import com.dodsleystudio.runicodyssey.spell.storm_domain.SummonBreezeSpell;
import com.dodsleystudio.runicodyssey.spell.storm_domain.WindwalkSpell;
import com.dodsleystudio.runicodyssey.spell.tide_domain.AquamorphSpell;
import com.dodsleystudio.runicodyssey.spell.tide_domain.SummonGuardiansSpell;
import com.dodsleystudio.runicodyssey.spell.tide_domain.TidalWaveSpell;
import com.dodsleystudio.runicodyssey.spell.tide_domain.WaterBubbleSpell;
import com.dodsleystudio.runicodyssey.spell.void_domain.EnderPocketSpell;
import com.dodsleystudio.runicodyssey.spell.void_domain.NetherShiftSpell;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

public class ModSpells {
    private static final Map<ResourceLocation, Spell> REGISTRY = new HashMap<>();
    private static final Map<Spell, ResourceLocation> IDS = new IdentityHashMap<>();

    // === SAGE SPELLS ===
    public static final ResourceLocation MEDITATION = register("meditation", new MeditationSpell());
    public static final ResourceLocation PLANT_GROWTH = register("plant_growth", new PlantGrowthSpell());
    public static final ResourceLocation MINIMORPH = register("minimorph", new MinimorphSpell());
    public static final ResourceLocation MEGAMORPH = register("megamorph", new MegamorphSpell());

    // === STONE SPELLS ===
    public static final ResourceLocation RAISE_WALL = register("raise_wall", new RaiseWallSpell());
    public static final ResourceLocation TUNNEL_BORE = register("tunnel_bore", new TunnelBoreSpell());
    public static final ResourceLocation FANGS = register("fangs", new FangsSpell());
    public static final ResourceLocation OREGURY = register("oregury", new OregurySpell());

    // === FROST SPELLS ===
    public static final ResourceLocation FLASH_FREEZE = register("flash_freeze", new FlashFreezeSpell());
    public static final ResourceLocation FREEZING_SPHERE = register("freezing_sphere", new FreezingSphereSpell());
    public static final ResourceLocation SUMMON_SNOW_GOLEMs = register("summon_snow_golems", new SummonSnowGolemsSpell());
    public static final ResourceLocation ICE_BRIDGE = register("ice_bridge", new IceBridgeSpell());

    // === STORM SPELLS ===
    public static final ResourceLocation CALL_LIGHTNING = register("call_lightning", new CallLightningSpell());
    public static final ResourceLocation WINDWALK = register("windwalk", new WindwalkSpell());
    public static final ResourceLocation CONTROL_WEATHER = register("control_weather", new ControlWeatherSpell());
    public static final ResourceLocation SUMMON_BREEZE = register("summon_breeze", new SummonBreezeSpell());

    // === TIDE SPELLS ===
    public static final ResourceLocation AQUAMORPH = register("aquamorph", new AquamorphSpell());
    public static final ResourceLocation WATER_BUBBLE = register("water_bubble", new WaterBubbleSpell());
    public static final ResourceLocation TIDAL_WAVE = register("tidal_wave", new TidalWaveSpell());
    public static final ResourceLocation SUMMON_GUARDIANS = register("summon_guardians", new SummonGuardiansSpell());

    // === FLAME SPELLS ===
    public static final ResourceLocation FLASH_IGNITE = register("flash_ignite", new FlashIgniteSpell());
    public static final ResourceLocation FIREBALL = register("fireball", new FireballSpell());
    public static final ResourceLocation LAVA_BUBBLE = register("lava_bubble", new LavaBubbleSpell());
    public static final ResourceLocation TRAILBLAZE = register("trailblaze", new TrailblazeSpell());

    // === VOID SPELLS ===
    public static final ResourceLocation NETHER_SHIFT = register("nether_shift", new NetherShiftSpell());
    public static final ResourceLocation ENDER_POCKET = register("ender_pocket", new EnderPocketSpell());
    public static final ResourceLocation DRAGONS_BREATH = register("dragons_breath", new DragonsBreathSpell());
    public static final ResourceLocation DIMENSION_DOOR = register("dimension_door", new DimensionDoorSpell());

    // === SCULK SPELLS ===
    public static final ResourceLocation SIPHON_ESSENCE = register("siphon_essence", new SiphonEssenceSpell());
    public static final ResourceLocation BLINDNESS = register("blindness", new BlindnessSpell());
    public static final ResourceLocation SONIC_BOOM = register("sonic_boom", new SonicBoomSpell());

    private static ResourceLocation register(String name, Spell spell) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, name);
        REGISTRY.put(id, spell);
        IDS.put(spell, id);
        return id;
    }

    public static Spell get(ResourceLocation id) {
        return REGISTRY.get(id);
    }

    public static ResourceLocation getId(Spell spell) {
        return IDS.get(spell);
    }
}
