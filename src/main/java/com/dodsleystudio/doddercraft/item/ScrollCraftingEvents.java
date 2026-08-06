package com.dodsleystudio.doddercraft.item;

import com.dodsleystudio.doddercraft.ModDataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = "doddercraft")
public class ScrollCraftingEvents {

    private static final int MAX_POWER = 12;
    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (left.is(Items.PAPER) && (right.is(Items.BONE_MEAL) || right.is(Items.BONE)) && right.getCount() >= 1) {
            int boneUsed = Math.min(right.getCount(), MAX_POWER);

            ItemStack output = new ItemStack(ModItems.PLANTGROWTHSCROLL.get());
            output.set(ModDataComponents.POWER.get(), boneUsed);

            event.setOutput(output);
            event.setMaterialCost(boneUsed);
            event.setCost(boneUsed);
        }
    }
}