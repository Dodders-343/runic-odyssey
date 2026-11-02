package com.dodsleystudio.runicodyssey.particle.effect;


public interface TickingParticleEffect {
    /** Called once per tick. Return true if this effect has finished and should be removed. */
    boolean tick();
}