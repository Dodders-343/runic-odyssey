package com.dodsleystudio.runicodyssey.recipe.events;

import com.dodsleystudio.runicodyssey.RunicOdyssey;

import com.dodsleystudio.runicodyssey.item.items.RuneItem;
import com.dodsleystudio.runicodyssey.item.items.WandItem;
import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class AnvilCraftingEvents {
    private static final int MAX_POWER = 8;

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (!(left.getItem() instanceof WandItem)) {
            return; // only wands go in the left slot for imbuing
        }

        if (!(right.getItem() instanceof RuneItem)) {
            return; // only runes are valid imbuing items
        }

        ResourceLocation runeSpellId = right.get(ModDataComponents.SPELL.get());
        if (runeSpellId == null) {
            return;
        }

        ItemStack output = left.copy();
        output.set(ModDataComponents.SPELL.get(), runeSpellId);

        Integer power = right.get(ModDataComponents.POWER.get());
        if (power != null) {
            output.set(ModDataComponents.POWER.get(), power);
        } else {
            output.remove(ModDataComponents.POWER.get());
            power = 1;
        }

        event.setOutput(output);
        event.setMaterialCost(1);
        event.setCost(2L*power);
    }
}