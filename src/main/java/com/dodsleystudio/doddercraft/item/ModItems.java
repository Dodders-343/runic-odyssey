package com.dodsleystudio.doddercraft.item;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.item.items.BlankRuneItem;
import com.dodsleystudio.doddercraft.item.items.RuneItem;
import com.dodsleystudio.doddercraft.item.items.WandItem;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Doddercraft.MODID);

    public static final DeferredItem<BlockItem> RUNIC_ENGRAVER =
            ITEMS.registerSimpleBlockItem("runic_engraver", ModBlocks.RUNIC_ENGRAVER);

    public static final DeferredItem<BlankRuneItem> BLANK_SAGE_RUNE =
            ITEMS.register("blank_sage_rune",
                    () -> new BlankRuneItem(SpellDomain.SAGE, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlankRuneItem> BLANK_FLAME_RUNE =
            ITEMS.register("blank_flame_rune",
                    () -> new BlankRuneItem(SpellDomain.FLAME, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlankRuneItem> BLANK_FROST_RUNE =
            ITEMS.register("blank_frost_rune",
                    () -> new BlankRuneItem(SpellDomain.FROST, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlankRuneItem> BLANK_STORM_RUNE =
            ITEMS.register("blank_storm_rune",
                    () -> new BlankRuneItem(SpellDomain.STORM, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlankRuneItem> BLANK_VOID_RUNE =
            ITEMS.register("blank_void_rune",
                    () -> new BlankRuneItem(SpellDomain.VOID, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlankRuneItem> BLANK_TIDE_RUNE =
            ITEMS.register("blank_tide_rune",
                    () -> new BlankRuneItem(SpellDomain.TIDE, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlankRuneItem> BLANK_STONE_RUNE =
            ITEMS.register("blank_stone_rune",
                    () -> new BlankRuneItem(SpellDomain.STONE, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlankRuneItem> BLANK_SCULK_RUNE =
            ITEMS.register("blank_sculk_rune",
                    () -> new BlankRuneItem(SpellDomain.SCULK, new Item.Properties().stacksTo(64)));

    public static final DeferredItem<WandItem> WAND =
            ITEMS.registerItem("wand", WandItem::new,
                    new Item.Properties()
                            .stacksTo(1)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> MEDITATION_RUNE =
            ITEMS.registerItem("meditation_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> PLANT_GROWTH_RUNE =
            ITEMS.registerItem("plant_growth_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> FIREBALL_RUNE =
            ITEMS.registerItem("fireball_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> LAVA_BUBBLE_RUNE =
            ITEMS.registerItem("lava_bubble_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> FLASH_FREEZE_RUNE =
            ITEMS.registerItem("flash_freeze_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> FREEZING_SPHERE_RUNE =
            ITEMS.registerItem("freezing_sphere_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> CALL_LIGHTNING_RUNE =
            ITEMS.registerItem("call_lightning_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> WINDWALK_RUNE =
            ITEMS.registerItem("windwalk_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> NETHER_SHIFT_RUNE =
            ITEMS.registerItem("nether_shift_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> ENDER_POCKET_RUNE =
            ITEMS.registerItem("ender_pocket_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> AQUAMORPH_RUNE =
            ITEMS.registerItem("aquamorph_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> WATER_BUBBLE_RUNE =
            ITEMS.registerItem("water_bubble_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> RAISE_WALL_RUNE =
            ITEMS.registerItem("raise_wall_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> TUNNEL_BORE_RUNE =
            ITEMS.registerItem("tunnel_bore_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> SIPHON_ESSENCE_RUNE =
            ITEMS.registerItem("siphon_essence_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> BLINDNESS_RUNE =
            ITEMS.registerItem("blindness_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
