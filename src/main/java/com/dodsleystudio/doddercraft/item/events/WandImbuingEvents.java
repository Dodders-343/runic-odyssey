package com.dodsleystudio.doddercraft.item.events;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.item.RuneItem;
import com.dodsleystudio.doddercraft.item.WandItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = "doddercraft")
public class WandImbuingEvents {
    private static final int MAX_POWER = 8;

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (!(left.getItem() instanceof WandItem)) {
            return; // only wands go in the left slot for imbuing
        }

        if (!(right.getItem() instanceof RuneItem)) {
            return; // only scrolls are valid imbuing reagents
        }

        ResourceLocation scrollSpellId = right.get(ModDataComponents.SPELL.get());
        if (scrollSpellId == null) {
            return;
        }

        ItemStack output = left.copy();
        output.set(ModDataComponents.SPELL.get(), scrollSpellId);

        Integer scrollPower = right.get(ModDataComponents.POWER.get());
        if (scrollPower != null) {
            output.set(ModDataComponents.POWER.get(), scrollPower);
        } else {
            output.remove(ModDataComponents.POWER.get());
            scrollPower = 1;
        }

        event.setOutput(output);
        event.setMaterialCost(1);
        event.setCost(2L*scrollPower);
    }
}