package com.dodsleystudio.runicodyssey.particle.effect;

import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class ParticleStreamEffect implements TickingParticleEffect {

    private final ServerLevel level;
    private final Vec3 start;
    private final Vec3 end;
    private final ParticleOptions primaryParticles;
    private final ParticleOptions secondaryParticles;
    private final int durationTicks;

    private int currentTick = 0;

    public ParticleStreamEffect(ServerLevel level, Vec3 start, Vec3 end, ParticleOptions primaryParticles, ParticleOptions secondaryParticles, int durationTicks) {
        this.level = level;
        this.start = start;
        this.end = end;
        this.primaryParticles = primaryParticles;
        this.secondaryParticles = secondaryParticles;
        this.durationTicks = durationTicks;
    }

    @Override
    public boolean tick() {
        ParticleShapeUtil.spawnParticleStream(level, start, end, primaryParticles, secondaryParticles);

        currentTick++;
        return currentTick > durationTicks;
    }
}