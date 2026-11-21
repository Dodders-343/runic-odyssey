package com.dodsleystudio.runicodyssey.recipe;

import com.dodsleystudio.runicodyssey.recipe.data.PowerCurve;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class RunicEngravingRecipeSerializer implements RecipeSerializer<RunicEngravingRecipe> {

    public static final MapCodec<RunicEngravingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    SpellDomain.CODEC.fieldOf("domain").forGetter(RunicEngravingRecipe::domain),
                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("catalyst").forGetter(RunicEngravingRecipe::catalyst),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(RunicEngravingRecipe::result),
                    PowerCurve.CODEC.forGetter(RunicEngravingRecipe::powerCurve)
            ).apply(instance, RunicEngravingRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, RunicEngravingRecipe> STREAM_CODEC = StreamCodec.composite(
            SpellDomain.STREAM_CODEC, RunicEngravingRecipe::domain,
            ByteBufCodecs.registry(Registries.ITEM), RunicEngravingRecipe::catalyst,
            ItemStack.STREAM_CODEC, RunicEngravingRecipe::result,
            PowerCurve.STREAM_CODEC.cast(), RunicEngravingRecipe::powerCurve,
            RunicEngravingRecipe::new
    );

    @Override
    public MapCodec<RunicEngravingRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, RunicEngravingRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}