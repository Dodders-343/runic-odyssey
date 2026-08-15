package com.dodsleystudio.doddercraft.item.events;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = "doddercraft")
public class RuneCraftingEvents {
    private static final int MAX_POWER = 8;

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        // TODO: the button needs to be replaced with an empty rune.
        if (left.is(Items.STONE_BUTTON)){
            // We have button, we make rune... but which rune?
            enspellRune(event);
        }
    }

    private static void enspellRune(AnvilUpdateEvent event){
        ItemStack right = event.getRight();

        // Set common power calculation, replace in specific cases
        int power = Math.min(right.getCount(), MAX_POWER);

        // === PLANT GROWTH RUNE ===
        if ((right.is(Items.BONE_MEAL) || right.is(Items.BONE)) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.PLANT_GROWTH_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power);
        }

        // === FIREBALL RUNE ===
        if (right.is(Items.BLAZE_ROD) && right.getCount() >= 8) {
            // Power works differently for fireballs
            power = Math.min((right.getCount()/8), MAX_POWER);

            ItemStack output = new ItemStack(ModItems.FIREBALL_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power * 8);
            event.setCost(power*3);
        }

        // === CALL LIGHTNING RUNE ===
        if (right.is(Items.LIGHTNING_ROD) && right.getCount() >= 8) {
            // Power works differently for Call Lightning Scrolls
            power = Math.min((right.getCount()/8), MAX_POWER);

            ItemStack output = new ItemStack(ModItems.CALL_LIGHTNING_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power * 8);
            event.setCost(power*3);
        }

        // === NETHER SHIFT RUNE ===
        if (right.is(Items.CRYING_OBSIDIAN) && right.getCount() >= 4) {
            ItemStack output = new ItemStack(ModItems.NETHER_SHIFT_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power*4);
            event.setCost(power*4);
        }

        // === ENDER POCKET RUNE ===
        if (right.is(Items.ENDER_EYE) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.ENDER_POCKET_RUNE.get());
            event.setOutput(output);
            event.setMaterialCost(1);
            event.setCost(1);
        }

        // === AQUAMORPH RUNE ===
        if (right.is(Items.NAUTILUS_SHELL) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.AQUAMORPH_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power);
        }

        if (right.is(Items.CONDUIT) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.AQUAMORPH_RUNE.get());
            output.set(ModDataComponents.POWER.get(), 9);

            event.setOutput(output);
            event.setMaterialCost(1);
            event.setCost(9);
        }

        // === Raise Wall Rune ===
        if (right.is(Items.COBBLESTONE) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.RAISE_WALL_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power);
        }
    }
}