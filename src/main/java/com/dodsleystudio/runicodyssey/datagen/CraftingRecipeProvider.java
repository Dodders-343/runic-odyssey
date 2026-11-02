package com.dodsleystudio.runicodyssey.datagen;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class CraftingRecipeProvider extends RecipeProvider {
    public CraftingRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.RUNIC_ENGRAVER)
                .pattern("QQQ")
                .pattern("ECE")
                .pattern("OOO")
                .define('E', Items.EMERALD)
                .define('O', Items.OBSIDIAN)
                .define('Q', Items.QUARTZ)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_emerald", has(Items.EMERALD))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.ECHO_SHARD)
                .pattern("SSS")
                .pattern("SAS")
                .pattern("SSS")
                .define('S', ModItems.SCULK_DUST)
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_sculk_dust", has(ModItems.SCULK_DUST))
                .save(output, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "echo_shard_from_sculk_dust"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_SAGE_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.VINE)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_STONE_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.FLINT)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_FROST_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.SNOWBALL)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_STORM_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.RAW_COPPER)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_TIDE_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.KELP)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_FLAME_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_VOID_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(Items.CHORUS_FRUIT)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_SCULK_RUNE.get())
                .requires(Items.CLAY_BALL)
                .requires(ModItems.SCULK_DUST)
                .unlockedBy("has_runic_engraver", has(ModItems.RUNIC_ENGRAVER))
                .save(output);
    }
}
