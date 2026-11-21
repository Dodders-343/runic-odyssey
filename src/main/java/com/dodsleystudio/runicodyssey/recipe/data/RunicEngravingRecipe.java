package com.dodsleystudio.runicodyssey.recipe.data;

import com.dodsleystudio.runicodyssey.recipe.ModRecipeTypes;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record RunicEngravingRecipe (
        SpellDomain domain,
        Item catalyst,
        ItemStack result, // The count is how many runes one craft makes, each from its own blank rune
        PowerCurve powerCurve
) implements Recipe<RunicEngravingRecipe.Input> {

    public int catalystConsumedFor(int power) {
        return powerCurve.catalystConsumedFor(power);
    }

    public int xpCostFor(int power) {
        return powerCurve.xpCostFor(power);
    }

    public int xpPointsFor(int power) {
        return powerCurve.xpPointsFor(power);
    }

    // Not used for actual matching (menu handles that directly via RunicRecipeCache),
    // but required to satisfy Recipe<Input>.
    @Override
    public boolean matches(Input input, Level level) {
        return input.catalyst().getItem() == catalyst;
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipeTypes.RUNIC_ENGRAVING.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeTypes.RUNIC_ENGRAVING_SERIALIZER.get();
    }

    // Minimal RecipeInput — just needs to expose what matches() checks.
    public record Input(ItemStack rune, ItemStack catalyst) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? rune : catalyst;
        }

        @Override
        public int size() {
            return 2;
        }
    }
}
