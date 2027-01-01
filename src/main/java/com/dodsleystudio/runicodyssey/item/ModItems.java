package com.dodsleystudio.runicodyssey.item;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.item.items.BlankRuneItem;
import com.dodsleystudio.runicodyssey.item.items.RuneItem;
import com.dodsleystudio.runicodyssey.item.items.WandItem;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RunicOdyssey.MODID);

    // Must be declared before the rune fields so they exist when the helpers add to them
    private static final List<DeferredItem<BlankRuneItem>> BLANK_RUNES = new ArrayList<>();
    private static final List<DeferredItem<RuneItem>> SPELL_RUNES = new ArrayList<>();

    public static final DeferredItem<BlockItem> RUNIC_ENGRAVER =
            ITEMS.registerSimpleBlockItem("runic_engraver", ModBlocks.RUNIC_ENGRAVER);

    // === MISC INGREDIENTS ===
    public static final DeferredItem<Item> SCULK_DUST = ITEMS.register("sculk_dust", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> IMPERFECT_DRAGONS_BREATH = ITEMS.register("imperfect_dragons_breath", () -> new Item(new Item.Properties()));

    // === BLANK RUNES ===
    public static final DeferredItem<BlankRuneItem> BLANK_SAGE_RUNE = registerBlankRune("blank_sage_rune", SpellDomain.SAGE);
    public static final DeferredItem<BlankRuneItem> BLANK_STONE_RUNE = registerBlankRune("blank_stone_rune", SpellDomain.STONE);
    public static final DeferredItem<BlankRuneItem> BLANK_FROST_RUNE = registerBlankRune("blank_frost_rune", SpellDomain.FROST);
    public static final DeferredItem<BlankRuneItem> BLANK_STORM_RUNE = registerBlankRune("blank_storm_rune", SpellDomain.STORM);
    public static final DeferredItem<BlankRuneItem> BLANK_TIDE_RUNE = registerBlankRune("blank_tide_rune", SpellDomain.TIDE);
    public static final DeferredItem<BlankRuneItem> BLANK_FLAME_RUNE = registerBlankRune("blank_flame_rune", SpellDomain.FLAME);
    public static final DeferredItem<BlankRuneItem> BLANK_VOID_RUNE = registerBlankRune("blank_void_rune", SpellDomain.VOID);
    public static final DeferredItem<BlankRuneItem> BLANK_SCULK_RUNE = registerBlankRune("blank_sculk_rune", SpellDomain.SCULK);

    public static final DeferredItem<WandItem> WAND =
            ITEMS.registerItem("wand", WandItem::new,
                    new Item.Properties()
                            .stacksTo(1)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    // === SPELL RUNES ===
    public static final DeferredItem<RuneItem> MEDITATION_RUNE = registerRune("meditation_rune");
    public static final DeferredItem<RuneItem> PLANT_GROWTH_RUNE = registerRune("plant_growth_rune");
    public static final DeferredItem<RuneItem> MINIMORPH_RUNE = registerRune("minimorph_rune");
    public static final DeferredItem<RuneItem> MEGAMORPH_RUNE = registerRune("megamorph_rune");

    public static final DeferredItem<RuneItem> RAISE_WALL_RUNE = registerRune("raise_wall_rune");
    public static final DeferredItem<RuneItem> TUNNEL_BORE_RUNE = registerRune("tunnel_bore_rune");
    public static final DeferredItem<RuneItem> OREGURY_RUNE = registerRune("oregury_rune");
    public static final DeferredItem<RuneItem> FANGS_RUNE = registerRune("fangs_rune");

    public static final DeferredItem<RuneItem> FLASH_FREEZE_RUNE = registerRune("flash_freeze_rune");
    public static final DeferredItem<RuneItem> FREEZING_SPHERE_RUNE = registerRune("freezing_sphere_rune");
    public static final DeferredItem<RuneItem> SUMMON_SNOW_GOLEMS_RUNE = registerRune("summon_snow_golems_rune");
    public static final DeferredItem<RuneItem> ICE_BRIDGE_RUNE = registerRune("ice_bridge_rune");

    public static final DeferredItem<RuneItem> CALL_LIGHTNING_RUNE = registerRune("call_lightning_rune");
    public static final DeferredItem<RuneItem> WINDWALK_RUNE = registerRune("windwalk_rune");
    public static final DeferredItem<RuneItem> CONTROL_WEATHER_RUNE = registerRune("control_weather_rune");
    public static final DeferredItem<RuneItem> SUMMON_BREEZE_RUNE = registerRune("summon_breeze_rune");

    public static final DeferredItem<RuneItem> AQUAMORPH_RUNE = registerRune("aquamorph_rune");
    public static final DeferredItem<RuneItem> WATER_BUBBLE_RUNE = registerRune("water_bubble_rune");
    public static final DeferredItem<RuneItem> TIDAL_WAVE_RUNE = registerRune("tidal_wave_rune");
    public static final DeferredItem<RuneItem> SUMMON_GUARDIANS_RUNE = registerRune("summon_guardians_rune");

    public static final DeferredItem<RuneItem> FLASH_IGNITE_RUNE = registerRune("flash_ignite_rune");
    public static final DeferredItem<RuneItem> FIREBALL_RUNE = registerRune("fireball_rune");
    public static final DeferredItem<RuneItem> LAVA_BUBBLE_RUNE = registerRune("lava_bubble_rune");
    public static final DeferredItem<RuneItem> TRAILBLAZE_RUNE = registerRune("trailblaze_rune");

    public static final DeferredItem<RuneItem> NETHER_SHIFT_RUNE = registerRune("nether_shift_rune");
    public static final DeferredItem<RuneItem> ENDER_POCKET_RUNE = registerRune("ender_pocket_rune");
    public static final DeferredItem<RuneItem> DRAGONS_BREATH_RUNE = registerRune("dragons_breath_rune");
    public static final DeferredItem<RuneItem> DIMENSION_DOOR_RUNE = registerRune("dimension_door_rune");

    public static final DeferredItem<RuneItem> SIPHON_ESSENCE_RUNE = registerRune("siphon_essence_rune");
    public static final DeferredItem<RuneItem> BLINDNESS_RUNE = registerRune("blindness_rune");
    public static final DeferredItem<RuneItem> SONIC_BOOM_RUNE = registerRune("sonic_boom_rune");

    private static DeferredItem<BlankRuneItem> registerBlankRune(String name, SpellDomain domain) {
        DeferredItem<BlankRuneItem> item = ITEMS.register(name,
                () -> new BlankRuneItem(domain, new Item.Properties().stacksTo(64)));
        BLANK_RUNES.add(item);
        return item;
    }

    private static DeferredItem<RuneItem> registerRune(String name) {
        DeferredItem<RuneItem> item = ITEMS.registerItem(name, RuneItem::new,
                new Item.Properties()
                        .stacksTo(16)
                        .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
        SPELL_RUNES.add(item);
        return item;
    }

    public static DeferredItem<BlankRuneItem> getBlankRune(SpellDomain domain) {
        for (DeferredItem<BlankRuneItem> rune : BLANK_RUNES) {
            if (rune.get().getDomain() == domain) {
                return rune;
            }
        }
        throw new IllegalArgumentException("No blank rune registered for domain " + domain);
    }

    public static List<DeferredItem<BlankRuneItem>> getBlankRunes() {
        return Collections.unmodifiableList(BLANK_RUNES);
    }

    public static List<DeferredItem<RuneItem>> getSpellRunes() {
        return Collections.unmodifiableList(SPELL_RUNES);
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
