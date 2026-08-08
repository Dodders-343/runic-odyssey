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
        if (left.is(Items.PAPER)){
            // We have paper, we make scroll... but which scroll?
            enspellScroll(event);
        }
    }

    private static void enspellScroll(AnvilUpdateEvent event){
        ItemStack right = event.getRight();

       // Set common power calculation, replace in specific cases
        int power = Math.min(right.getCount(), MAX_POWER);

        if ((right.is(Items.BONE_MEAL) || right.is(Items.BONE)) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.PLANTGROWTHSCROLL.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power);
        }

        if (right.is(Items.BLAZE_ROD) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.FIREBALLSCROLL.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power*3);
        }

        if (right.is(Items.CRYING_OBSIDIAN) && right.getCount() >= 4) {
            ItemStack output = new ItemStack(ModItems.NETHERSHIFTSCROLL.get());
            event.setOutput(output);
            event.setMaterialCost(4);
            event.setCost(8);
        }

        if (right.is(Items.ENDER_EYE) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.ENDERPOCKETSCROLL.get());
            event.setOutput(output);
            event.setMaterialCost(1);
            event.setCost(1);
        }
    }
}