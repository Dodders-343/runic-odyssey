package com.dodsleystudio.doddercraft.recipe.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.recipe.RunicRecipeCache;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@EventBusSubscriber(modid = Doddercraft.MODID)
public final class RecipeCacheEvents {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        RunicRecipeCache.rebuild(
                event.getServer().getRecipeManager()
        );
    }
}