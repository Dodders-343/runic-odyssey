package com.dodsleystudio.runicodyssey.recipe.events;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.recipe.RunicRecipeCache;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public final class RecipeCacheEvents {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        RunicRecipeCache.rebuild(event.getServer().getRecipeManager());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        // A null player means datapacks were reloaded for everyone (/reload), not just one player joining
        if (event.getPlayer() != null) return;

        RunicRecipeCache.rebuild(event.getPlayerList().getServer().getRecipeManager());
    }
}
