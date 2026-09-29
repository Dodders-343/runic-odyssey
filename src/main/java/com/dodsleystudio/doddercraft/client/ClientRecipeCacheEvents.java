package com.dodsleystudio.doddercraft.client;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.recipe.RunicRecipeCache;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;

/** Keeps the client's Runic Engraving recipes current, including when connected to a dedicated server */
@EventBusSubscriber(modid = Doddercraft.MODID, value = Dist.CLIENT)
public final class ClientRecipeCacheEvents {

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        RunicRecipeCache.rebuild(event.getRecipeManager());
    }
}
