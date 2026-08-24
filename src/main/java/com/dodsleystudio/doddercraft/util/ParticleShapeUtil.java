package com.dodsleystudio.doddercraft.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class ParticleShapeUtil {

    /**
     * Draws a ring of particles around a central point on the horizontal plane.
     *
     * @param center         the center of the ring.
     * @param radius         horizontal distance of each particle from the center.
     * @param pointCount     number of particles evenly spaced around the ring — higher = smoother/denser.
     * @param particle       the particle type to draw.
     * @param rotationOffset base rotation angle in radians — animate this over time (e.g.
     *                       {@code level.getGameTime() * speed}) to make the ring visibly spin, or
     *                       use it to sync/offset against other shapes drawn in the same tick.
     */
    public static void ringAt(ServerLevel level, Vec3 center, double radius, int pointCount, ParticleOptions particle, double rotationOffset) {
        for (int i = 0; i < pointCount; i++) {
            double angle =  rotationOffset + (Math.PI * 2.0D / pointCount) * i;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(particle, x, center.y, z, 1, 0, 0, 0, 0);
        }
    }

    /**
     * Draws a multi-strand helix rising from the floor around a central axis.
     *
     * @param base           the point at the bottom of the helix (floor level).
     * @param radius         horizontal distance of each strand from the central axis.
     * @param height         total vertical span of the helix.
     * @param strandCount    number of separate rotating strands (evenly spaced around the axis).
     * @param pointsPerStrand how many particles make up each strand. Higher = smoother/denser.
     * @param turns          how many full rotations the helix makes over its full height.
     * @param rotationOffset base rotation angle in radians, shared starting point for all strands.
     *                       Reuse this to sync/offset against other shapes (e.g. gradually revealing rings).
     */
    public static void helixAt(ServerLevel level, Vec3 base, double radius, double height, int strandCount,
                               int pointsPerStrand, double turns, ParticleOptions particle, double rotationOffset) {

        for (int strand = 0; strand < strandCount; strand++) {
            double strandOffset = rotationOffset + (Math.PI * 2.0D / strandCount) * strand;

            for (int i = 0; i < pointsPerStrand; i++) {
                double t = (double) i / (pointsPerStrand - 1); // 0.0 at floor -> 1.0 at top

                double y = base.y + t * height;
                double angle = strandOffset + (t * turns * Math.PI * 2.0D);

                double x = base.x + Math.cos(angle) * radius;
                double z = base.z + Math.sin(angle) * radius;

                level.sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
            }
        }
    }

    /**
     * Draws a multi-strand helix rising from the floor around a central axis, revealed
     * progressively based on {@code progress} rather than being fully formed all at once.
     * Intended for use by being used over several ticks, redrawn each tick as {@code progress} increases
     * from 0.0 to 1.0 over the duration of a cast.
     *
     * <p>Both the current height and the particle density scale with {@code progress}, so the
     * helix grows upward from the floor while staying visually consistent in density throughout
     * — rather than starting sparse/broken and filling in only once it reaches full height. The
     * twist tightness (turns per unit height) is also held constant as it grows, so the spiral
     * doesn't appear to loosen or over-wind as it rises.
     *
     * @param base              the point at the bottom of the helix (floor level).
     * @param radius            horizontal distance of each strand from the central axis.
     * @param maxHeight         the helix's total vertical span once fully formed (at progress 1.0).
     * @param strandCount       number of separate rotating strands (evenly spaced around the axis).
     * @param maxPointsPerStrand particle count per strand once fully formed — actual density scales
     *                          down proportionally with {@code progress} as the helix is still rising.
     * @param turns             how many full rotations the helix makes over its full height.
     * @param rotationOffset    base rotation angle in radians, shared starting point for all strands —
     *                          reuse this to sync/offset against other shapes (e.g. gradually revealing rings),
     *                          or animate it over time to make the whole helix spin.
     * @param progress          0.0 to 1.0; how much of the helix has risen so far. Automatically clamped.
     */
    public static void helixRising(ServerLevel level, Vec3 base, double radius, double maxHeight,
                                   int strandCount, int maxPointsPerStrand, double turns, ParticleOptions particle,
                                   double rotationOffset, float progress) {

        double currentHeight = maxHeight * progress;
        int currentPoints = 1 + (int) (maxPointsPerStrand * progress);

        for (int strand = 0; strand < strandCount; strand++) {
            double strandOffset = rotationOffset + (Math.PI * 2.0D / strandCount) * strand;

            for (int i = 0; i < currentPoints; i++) {
                double t = currentPoints == 1 ? 0.0 : (double) i / (currentPoints - 1);

                double y = base.y + t * currentHeight;
                double angle = strandOffset + (t * (currentHeight / maxHeight) * turns * Math.PI * 2.0D);

                double x = base.x + Math.cos(angle) * radius;
                double z = base.z + Math.sin(angle) * radius;

                level.sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
            }
        }
    }

    /**
     * Draws a straight line of particles between two points, with slight per-particle
     * jitter, so it reads as an organic stream rather than a perfectly rigid line. Optionally
     * spawns a single stray "traveling" particle somewhere along the line each call, for a
     * subtle sense of motion/energy flow — see the overload without {@code secondaryParticles}
     * to omit this.
     *
     * <p>Note this method draws the entire line fresh each call with no animation of its own —
     * for a stream that visibly travels along its length over time, the sampling needs to be
     * offset by an external time-based phase (e.g. {@code level.getGameTime()}) at the call site.
     *
     * @param start             the point the stream originates from.
     * @param end                the point the stream travels toward.
     * @param primaryParticles  the main particle type drawn evenly along the full line.
     * @param secondaryParticles optional accent particle type spawned once, at a random point
     *                           along the line, roughly 35% of calls — pass {@code null} (or use
     *                           the two-particle overload) to skip this entirely.
     */
    public static void spawnParticleStream(ServerLevel level, Vec3 start, Vec3 end, ParticleOptions primaryParticles, ParticleOptions secondaryParticles) {
        Vec3 direction = end.subtract(start);
        double distance = direction.length();
        if (distance <= 0.1D) { return; }

        direction = direction.normalize();

        for (double d = 0; d < distance; d += 0.3D) {
            Vec3 position = start.add(direction.scale(d));

            // Slight random movement
            position = position.add(
                    (level.random.nextDouble() - 0.5D) * 0.12D,
                    (level.random.nextDouble() - 0.5D) * 0.12D,
                    (level.random.nextDouble() - 0.5D) * 0.12D
            );

            level.sendParticles(primaryParticles, position.x, position.y, position.z, 1,
                    0, 0, 0, 0);
        }

        // secondary particles travelling down the tether
        if (secondaryParticles != null && level.random.nextFloat() < 0.35F) {
            Vec3 secPartPos = start.add(direction.scale(distance * level.random.nextDouble()));
            level.sendParticles(secondaryParticles, secPartPos.x, secPartPos.y, secPartPos.z, 1,
                    0.02D, 0.02D, 0.02D, 0.0D);
        }
    }

    /**
     * Overload of {@link #spawnParticleStream(ServerLevel, Vec3, Vec3, ParticleOptions, ParticleOptions)}
     * with no secondary/accent particle - draws just the main line.
     *
     * @param start            the point the stream originates from.
     * @param end               the point the stream travels toward.
     * @param primaryParticles the particle type drawn evenly along the full line.
     */
    public static void spawnParticleStream(ServerLevel level, Vec3 start, Vec3 end, ParticleOptions primaryParticles) {
        spawnParticleStream(level, start, end, primaryParticles, null);
    }
}
