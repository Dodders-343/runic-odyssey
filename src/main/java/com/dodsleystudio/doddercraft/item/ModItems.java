package com.dodsleystudio.doddercraft.item;

import com.dodsleystudio.doddercraft.Doddercraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Doddercraft.MODID);

    public static final DeferredItem<WandItem> SPELLSTICK =
            ITEMS.registerItem("spell_stick", WandItem::new,
                    new Item.Properties()
                            .stacksTo(1)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<ScrollItem> PLANTGROWTHSCROLL =
            ITEMS.registerItem("plant_growth_scroll", ScrollItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<ScrollItem> FIREBALLSCROLL =
            ITEMS.registerItem("fireball_scroll", ScrollItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<ScrollItem> NETHERSHIFTSCROLL =
            ITEMS.registerItem("nether_shift_scroll", ScrollItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<ScrollItem> ENDERPOCKETSCROLL =
            ITEMS.registerItem("ender_pocket_scroll", ScrollItem::new,
                    new Item.Properties()
                            .stacksTo(16)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
