package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.particle.ParticleEffectManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class ModTickHandler {

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ParticleEffectManager.onServerTick();
    }
}