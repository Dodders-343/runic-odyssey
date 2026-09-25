package com.dodsleystudio.doddercraft.particle;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.particle.effect.TickingParticleEffect;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** Specifically for stateful particle effect queuing */
@EventBusSubscriber(modid = Doddercraft.MODID)
public class ParticleEffectManager {
    private static final List<TickingParticleEffect> ACTIVE = new ArrayList<>();

    public static void register(TickingParticleEffect effect) {
        ACTIVE.add(effect);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ACTIVE.removeIf(TickingParticleEffect::tick);
    }
}
