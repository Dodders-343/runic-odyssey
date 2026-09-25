package com.dodsleystudio.doddercraft.recipe;

import com.dodsleystudio.doddercraft.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.doddercraft.spell.core.SpellDomain;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class RunicRecipeCache {

    private static Map<SpellDomain, Map<Item, RunicEngravingRecipe>> BY_DOMAIN_AND_CATALYST =
            Map.of();

    public static void rebuild(RecipeManager manager) {
        Map<SpellDomain, Map<Item, RunicEngravingRecipe>> map =
                new EnumMap<>(SpellDomain.class);

        var recipes = manager.getAllRecipesFor(
                ModRecipeTypes.RUNIC_ENGRAVING.get()
        );

        for (RecipeHolder<RunicEngravingRecipe> holder : recipes) {
            RunicEngravingRecipe recipe = holder.value();

            map.computeIfAbsent(recipe.domain(), d -> new HashMap<>())
                    .put(recipe.catalyst(), recipe);
        }

        BY_DOMAIN_AND_CATALYST = map;
    }

    @Nullable
    public static RunicEngravingRecipe find(
            SpellDomain domain,
            Item catalyst
    ) {
        Map<Item, RunicEngravingRecipe> byCatalyst =
                BY_DOMAIN_AND_CATALYST.get(domain);

        if (byCatalyst == null) {
            return null;
        }

        return byCatalyst.get(catalyst);
    }
}