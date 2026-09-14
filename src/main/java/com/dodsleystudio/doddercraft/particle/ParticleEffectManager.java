package com.dodsleystudio.doddercraft.particle;

import com.dodsleystudio.doddercraft.particle.effect.TickingParticleEffect;

import java.util.ArrayList;
import java.util.List;

/** Specifically for stateful particle effect queuing */
public class ParticleEffectManager {
    private static final List<TickingParticleEffect> ACTIVE = new ArrayList<>();

    public static void register(TickingParticleEffect effect) {
        ACTIVE.add(effect);
    }

    public static void onServerTick() {
        ACTIVE.removeIf(TickingParticleEffect::tick);
    }
}