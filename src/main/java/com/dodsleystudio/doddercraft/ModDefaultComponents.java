package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.item.ModItems;
import com.dodsleystudio.doddercraft.item.ScrollItem;
import com.dodsleystudio.doddercraft.spell.ModSpells;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

public class ModDefaultComponents {
    public static void modify(ModifyDefaultComponentsEvent event) {
        modifyScrolls(event);
    }

    private static void modifyScrolls(ModifyDefaultComponentsEvent event) {
        // Applies to every ScrollItem, present and future, with no per-item repetition
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof ScrollItem) {
                event.modify(item, builder -> builder
                        .set(ModDataComponents.CONSUME_ON_CAST.get(), true)
                        .set(ModDataComponents.COST_OVERRIDE.get(), 0));
            }
        }

        // per-scroll
        event.modify(ModItems.PLANTGROWTHSCROLL.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.PLANT_GROWTH));

        event.modify(ModItems.FIREBALLSCROLL.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.FIREBALL));

        event.modify(ModItems.NETHERSHIFTSCROLL.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.NETHER_SHIFT));

        event.modify(ModItems.ENDERPOCKETSCROLL.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.ENDER_POCKET));
    }
}