package com.dodsleystudio.runicodyssey.item;

import com.dodsleystudio.runicodyssey.item.items.RuneItem;
import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpells;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModDefaultComponents {
    private static final String RUNE_SUFFIX = "_rune";
    private static final int DEFAULT_POWER = 1;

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

        // Each spell rune casts the spell sharing its id, e.g. runic_odyssey:fireball_rune -> runic_odyssey:fireball.
        // Runes from anywhere but the engraver (creative, trades, loot, /give) are power 1, and stack with engraved
        // power 1 runes since a component equal to its default isn't stored
        for (DeferredItem<RuneItem> rune : ModItems.getSpellRunes()) {
            ResourceLocation spellId = spellIdFor(rune.getId());
            event.modify(rune.get(), builder -> builder
                    .set(ModDataComponents.SPELL.get(), spellId)
                    .set(ModDataComponents.POWER.get(), DEFAULT_POWER));
        }
    }

    private static ResourceLocation spellIdFor(ResourceLocation runeId) {
        String path = runeId.getPath();
        if (path.endsWith(RUNE_SUFFIX)) {
            ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath(
                    runeId.getNamespace(), path.substring(0, path.length() - RUNE_SUFFIX.length()));
            if (ModSpells.get(spellId) != null) {
                return spellId;
            }
        }
        throw new IllegalStateException("No spell registered for rune " + runeId);
    }
}