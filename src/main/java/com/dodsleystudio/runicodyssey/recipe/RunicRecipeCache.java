package com.dodsleystudio.runicodyssey.recipe;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import javax.annotation.Nullable;
import java.util.*;

/**
 * Runic Engraving recipes grouped by domain, then catalyst.
 * Rebuilt on both sides: by the server when datapacks load (RecipeCacheEvents) and by the client
 * when recipes are synced to it (ClientRecipeCacheEvents). In singleplayer both sides share this
 * static, which is safe because both rebuild it from the same recipes.
 */
public final class RunicRecipeCache {

    // volatile: rebuilt on one thread (server or client) and read on others
    private static volatile Map<SpellDomain, Map<Item, RunicEngravingRecipe>> BY_DOMAIN_AND_CATALYST =
            Map.of();

    public static void rebuild(RecipeManager manager) {
        Map<SpellDomain, Map<Item, RunicEngravingRecipe>> map = new EnumMap<>(SpellDomain.class);

        // Sorted by id so allForDomain has a stable order for display
        List<RecipeHolder<RunicEngravingRecipe>> recipes = manager.getAllRecipesFor(
                ModRecipeTypes.RUNIC_ENGRAVING.get()
        ).stream().sorted(Comparator.comparing(holder -> holder.id().toString())).toList();

        for (RecipeHolder<RunicEngravingRecipe> holder : recipes) {
            RunicEngravingRecipe recipe = holder.value();

            RunicEngravingRecipe replaced = map.computeIfAbsent(recipe.domain(), d -> new LinkedHashMap<>())
                    .put(recipe.catalyst(), recipe);

            if (replaced != null) {
                RunicOdyssey.LOGGER.warn("Runic Engraving recipe {} replaces another {} recipe using the same catalyst ({})",
                        holder.id(), recipe.domain(), recipe.catalyst());
            }
        }

        BY_DOMAIN_AND_CATALYST = map;
    }

    @Nullable
    public static RunicEngravingRecipe find(SpellDomain domain, Item catalyst) {
        Map<Item, RunicEngravingRecipe> byCatalyst =
                BY_DOMAIN_AND_CATALYST.get(domain);

        if (byCatalyst == null) {
            return null;
        }

        return byCatalyst.get(catalyst);
    }

    public static Collection<RunicEngravingRecipe> allForDomain(SpellDomain domain) {
        Map<Item, RunicEngravingRecipe> byCatalyst = BY_DOMAIN_AND_CATALYST.get(domain);

        if (byCatalyst == null) {
            return List.of();
        }

        return Collections.unmodifiableCollection(byCatalyst.values());
    }
}
