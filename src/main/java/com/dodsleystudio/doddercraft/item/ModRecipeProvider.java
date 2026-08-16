package com.dodsleystudio.doddercraft.item;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_SAGE_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.VINE)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_FLAME_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_FROST_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.SNOWBALL)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_STORM_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.RAW_COPPER)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_VOID_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.ENDER_PEARL)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_TIDE_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.KELP)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_STONE_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.FLINT)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_SCULK_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.ROTTEN_FLESH)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);
    }
}
