package com.dodsleystudio.runicodyssey.recipe;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, RunicOdyssey.MODID);

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, RunicOdyssey.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<RunicEngravingRecipe>> RUNIC_ENGRAVING =
            RECIPE_TYPES.register("runic_engraving", () -> new RecipeType<RunicEngravingRecipe>() {
                @Override
                public String toString() { return "runic_engraving";}
            });

    public static final DeferredHolder<RecipeSerializer<?>, RunicEngravingRecipeSerializer> RUNIC_ENGRAVING_SERIALIZER =
            SERIALIZERS.register("runic_engraving", RunicEngravingRecipeSerializer::new);

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        SERIALIZERS.register(modEventBus);
    }
}