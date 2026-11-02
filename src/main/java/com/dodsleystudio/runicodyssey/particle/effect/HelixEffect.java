package com.dodsleystudio.runicodyssey.particle.effect;

import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class HelixEffect implements TickingParticleEffect {

    private final ServerLevel level;
    private final Vec3 base;
    private final double radius;
    private final double maxHeight;
    private final int strandCount;
    private final int maxPointsPerStrand;
    private final double turns;
    private final ParticleOptions particle;
    private final double rotationSpeed;
    private final int durationTicks;
    private final boolean inverted;

    private int currentTick = 0;

    public HelixEffect(ServerLevel level, Vec3 base, double radius, double maxHeight, int strandCount,
                       int maxPointsPerStrand, double turns, ParticleOptions particle,
                       double rotationSpeed, int durationTicks, boolean inverted) {
        this.level = level;
        this.base = base;
        this.radius = radius;
        this.maxHeight = maxHeight;
        this.strandCount = strandCount;
        this.maxPointsPerStrand = maxPointsPerStrand;
        this.turns = turns;
        this.particle = particle;
        this.rotationSpeed = rotationSpeed;
        this.durationTicks = durationTicks;
        this.inverted = inverted;
    }

    public HelixEffect(ServerLevel level, Vec3 base, double radius, double maxHeight, int strandCount,
                       int maxPointsPerStrand, double turns, ParticleOptions particle,
                       double rotationSpeed, int durationTicks) {
        this(level, base, radius, maxHeight, strandCount, maxPointsPerStrand,
                turns, particle, rotationSpeed, durationTicks, false);
    }

    @Override
    public boolean tick() {
        float progress = (float) currentTick / durationTicks;
        progress = Mth.clamp(progress, 0.0F, 1.0F);
        double rotationOffset = rotationSpeed * currentTick;

        if (inverted) {
            Vec3 top = base.add(0, maxHeight, 0);
            ParticleShapeUtil.helixFalling(
                    level, top, radius, maxHeight, strandCount,
                    maxPointsPerStrand, turns, particle, rotationOffset, progress
            );
        } else {
            ParticleShapeUtil.helixRising(
                    level, base, radius, maxHeight, strandCount,
                    maxPointsPerStrand, turns, particle, rotationOffset, progress
            );
        }

        currentTick++;
        return currentTick > durationTicks;
    }
}