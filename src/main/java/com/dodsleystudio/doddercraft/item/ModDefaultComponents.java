package com.dodsleystudio.doddercraft.item;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.item.items.RuneItem;
import com.dodsleystudio.doddercraft.spell.ModSpells;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

public class ModDefaultComponents {
    public static void modify(ModifyDefaultComponentsEvent event) {
        modifyRunes(event);
    }

    private static void modifyRunes(ModifyDefaultComponentsEvent event) {
        // Applies to every RuneItem, present and future, with no per-item repetition
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof RuneItem) {
                event.modify(item, builder -> builder
                        .set(ModDataComponents.CONSUME_ON_CAST.get(), true)
                        .set(ModDataComponents.COST_OVERRIDE.get(), 0));
            }
        }

        // per-rune
        event.modify(ModItems.MEDITATION_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.MEDITATION));

        event.modify(ModItems.PLANT_GROWTH_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.PLANT_GROWTH));

        event.modify(ModItems.FIREBALL_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.FIREBALL));

        event.modify(ModItems.LAVA_BUBBLE_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.LAVA_BUBBLE));

        event.modify(ModItems.FLASH_FREEZE_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.FLASH_FREEZE));

        event.modify(ModItems.FREEZING_SPHERE_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.FREEZING_SPHERE));

        event.modify(ModItems.CALL_LIGHTNING_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.CALL_LIGHTNING));

        event.modify(ModItems.WINDWALK_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.WINDWALK));

        event.modify(ModItems.NETHER_SHIFT_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.NETHER_SHIFT));

        event.modify(ModItems.ENDER_POCKET_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.ENDER_POCKET));

        event.modify(ModItems.AQUAMORPH_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.AQUAMORPH));

        event.modify(ModItems.WATER_BUBBLE_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.WATER_BUBBLE));

        event.modify(ModItems.RAISE_WALL_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.RAISE_WALL));

        event.modify(ModItems.TUNNEL_BORE_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.TUNNEL_BORE));

        event.modify(ModItems.SIPHON_ESSENCE_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.SIPHON_ESSENCE));

        event.modify(ModItems.BLINDNESS_RUNE.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.BLINDNESS));
    }
}