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
        ItemStack right = event.getRight();

        // Set common power calculation, replace in specific cases
        int power = Math.min(right.getCount(), MAX_POWER);

        if (left.is(ModItems.BLANK_SAGE_RUNE)) {
            enspellSageRune(event, right, power);
            return;
        }

        if (left.is(ModItems.BLANK_FLAME_RUNE)) {
            enspellFlameRune(event, right, power);
            return;
        }

        if (left.is(ModItems.BLANK_FROST_RUNE)) {
            enspellFrostRune(event, right, power);
            return;
        }

        if (left.is(ModItems.BLANK_STORM_RUNE)) {
            enspellStormRune(event, right, power);
            return;
        }

        if (left.is(ModItems.BLANK_VOID_RUNE)) {
            enspellVoidRune(event, right, power);
            return;
        }

        if (left.is(ModItems.BLANK_TIDE_RUNE)) {
            enspellTideRune(event, right, power);
            return;
        }

        if (left.is(ModItems.BLANK_STONE_RUNE)){
            enspellStoneRune(event, right, power);
            return;
        }

        if (left.is(ModItems.BLANK_SCULK_RUNE)){
            enspellSculkRune(event, right, power);
        }
    }

    private static void enspellSageRune(AnvilUpdateEvent event, ItemStack right, int power) {
        // === PLANT GROWTH RUNE ===
        if ((right.is(Items.BONE_MEAL) || right.is(Items.BONE)) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.PLANT_GROWTH_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power);
        }
    }

    private static void enspellFlameRune(AnvilUpdateEvent event, ItemStack right, int power) {
        // === FIREBALL RUNE ===
        if (right.is(Items.BLAZE_ROD) && right.getCount() >= 8) {
            // Power works differently for fireballs
            power = Math.min((right.getCount()/8), MAX_POWER);

            ItemStack output = new ItemStack(ModItems.FIREBALL_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power * 8);
            event.setCost(power*2);
        }
    }

    private static void enspellFrostRune(AnvilUpdateEvent event, ItemStack right, int power) {
        // === FLASH FREEZE RUNE ===
        if (right.is(Items.SNOWBALL) && right.getCount() >= 8) {
            ItemStack output = new ItemStack(ModItems.FLASH_FREEZE_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power);
        }
    }

    private static void enspellStormRune(AnvilUpdateEvent event, ItemStack right, int power) {
        // === CALL LIGHTNING RUNE ===
        if (right.is(Items.LIGHTNING_ROD) && right.getCount() >= 8) {
            // Power works differently for Call Lightning Scrolls
            power = Math.min((right.getCount()/8), MAX_POWER);

            ItemStack output = new ItemStack(ModItems.CALL_LIGHTNING_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power * 8);
            event.setCost(power*2);
        }
    }

    private static void enspellVoidRune(AnvilUpdateEvent event, ItemStack right, int power) {
        // === NETHER SHIFT RUNE ===
        if (right.is(Items.CRYING_OBSIDIAN) && right.getCount() >= 2) {
            ItemStack output = new ItemStack(ModItems.NETHER_SHIFT_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power*2);
            event.setCost(power*2);
        }

        // === ENDER POCKET RUNE ===
        if (right.is(Items.ENDER_EYE) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.ENDER_POCKET_RUNE.get());
            event.setOutput(output);
            event.setMaterialCost(1);
            event.setCost(1);
        }
    }

    private static void enspellTideRune(AnvilUpdateEvent event, ItemStack right, int power) {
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
    }

    private static void enspellStoneRune(AnvilUpdateEvent event, ItemStack right, int power){
        // === Raise Wall Rune ===
        if (right.is(Items.COBBLESTONE) && right.getCount() >= 1) {
            ItemStack output = new ItemStack(ModItems.RAISE_WALL_RUNE.get());
            output.set(ModDataComponents.POWER.get(), power);

            event.setOutput(output);
            event.setMaterialCost(power);
            event.setCost(power);
        }
    }

    private static void enspellSculkRune(AnvilUpdateEvent event, ItemStack right, int power){
        // TODO: ADD SOUL SPELLS
    }
}