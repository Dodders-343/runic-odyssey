package com.dodsleystudio.doddercraft.item;

import com.dodsleystudio.doddercraft.Doddercraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Doddercraft.MODID);


    public static final DeferredItem<BlankRuneItem> BLANK_SAGE_RUNE =
            ITEMS.registerItem("blank_sage_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<BlankRuneItem> BLANK_FLAME_RUNE =
            ITEMS.registerItem("blank_flame_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<BlankRuneItem> BLANK_FROST_RUNE =
            ITEMS.registerItem("blank_frost_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<BlankRuneItem> BLANK_STORM_RUNE =
            ITEMS.registerItem("blank_storm_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<BlankRuneItem> BLANK_VOID_RUNE =
            ITEMS.registerItem("blank_void_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<BlankRuneItem> BLANK_TIDE_RUNE =
            ITEMS.registerItem("blank_tide_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<BlankRuneItem> BLANK_STONE_RUNE =
            ITEMS.registerItem("blank_stone_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<BlankRuneItem> BLANK_SCULK_RUNE =
            ITEMS.registerItem("blank_sculk_rune", BlankRuneItem::new,
                    new Item.Properties()
                            .stacksTo(64));

    public static final DeferredItem<WandItem> WAND =
            ITEMS.registerItem("wand", WandItem::new,
                    new Item.Properties()
                            .stacksTo(1)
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

    public static final DeferredItem<RuneItem> FLASH_FREEZE_RUNE =
            ITEMS.registerItem("flash_freeze_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> CALL_LIGHTNING_RUNE =
            ITEMS.registerItem("call_lightning_rune", RuneItem::new,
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

    public static final DeferredItem<RuneItem> RAISE_WALL_RUNE =
            ITEMS.registerItem("raise_wall_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<RuneItem> SIPHON_ESSENCE_RUNE =
            ITEMS.registerItem("siphon_essence_rune", RuneItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
