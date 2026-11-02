package com.dodsleystudio.runicodyssey.spell.common;

import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class CastVisualUtil {

    public static final double REFERENCE_HEIGHT = 1.8; // standing player
    private static final double BASE_RADIUS = 0.75;
    private static final double BASE_HEIGHT = 2.0;
    private static final int BASE_POINTS = 20;
    private static final int MIN_POINTS = 6;
    private static final int MAX_POINTS = 120;
    private static final int STRANDS = 3;
    private static final double TURNS = 1.5;
    private static final double DEFAULT_ROTATION_SPEED = 0.1;
    private static final double MAX_COUNT_SCALE = 4.0;
    private static final double GATHER_BASE_RADIUS = 5.0;
    private static final double GATHER_BASE_HEIGHT = 2.5;
    private static final int GATHER_BASE_POINTS = 20;
    private static final double HAND_SPREAD_X = 0.15;
    private static final double HAND_SPREAD_Y = 0.25;
    private static final double HAND_SPEED = 0.01;

    private CastVisualUtil() {}

    public static double scaleOf(LivingEntity entity) {
        return entity.getDimensions(Pose.STANDING).height() / REFERENCE_HEIGHT;
    }

    public static Vec3 pointOnBody(LivingEntity entity, double heightFraction) {
        return entity.position().add(0.0D, entity.getDimensions(Pose.STANDING).height() * heightFraction, 0.0D);
    }

    public static void burst(ServerLevel level, Vec3 at, LivingEntity sizedBy, ParticleOptions particle, int count,
                             double spreadX, double spreadY, double spreadZ, double speed) {
        double scale = scaleOf(sizedBy);

        level.sendParticles(particle, at.x, at.y, at.z, scaledCount(sizedBy, count),
                spreadX * scale, spreadY * scale, spreadZ * scale, speed);
    }

    public static int scaledCount(LivingEntity sizedBy, int count) {
        return Math.max(1, (int) Math.round(count * Math.min(scaleOf(sizedBy), MAX_COUNT_SCALE)));
    }

    public static Vec3 handBurst(ServerLevel level, Player caster, ParticleOptions particle, int count) {
        Vec3 hand = SpellUtil.getHandPosition(caster);
        burst(level, hand, caster, particle, count, HAND_SPREAD_X, HAND_SPREAD_Y, HAND_SPREAD_X, HAND_SPEED);
        return hand;
    }

    public static Vec3 handCharge(ServerLevel level, Player caster, ParticleOptions particle, float progress) {
        return handBurst(level, caster, particle, 1 + (int) (progress * 2.0F));
    }

    public static void gatherInward(ServerLevel level, LivingEntity entity, ParticleOptions particle, float progress,
                                    long seed) {
        double scale = scaleOf(entity);
        int points = Mth.clamp((int) Math.round(GATHER_BASE_POINTS * scale), MIN_POINTS, MAX_POINTS);

        ParticleShapeUtil.gatherInward(level, entity.getEyePosition(), GATHER_BASE_RADIUS * scale,
                GATHER_BASE_HEIGHT * scale, points, particle, progress, seed);
    }

    public static void helixFalling(ServerLevel level, LivingEntity entity, Vec3 top, ParticleOptions particle,
                                    float progress, double baseRadius, double baseDepth, int basePoints) {
        double scale = scaleOf(entity);
        int pointsPerStrand = Mth.clamp((int) Math.round(basePoints * scale), MIN_POINTS, MAX_POINTS);

        ParticleShapeUtil.helixFalling(level, top, baseRadius * scale, baseDepth * scale, STRANDS, pointsPerStrand,
                TURNS, particle, level.getGameTime() * DEFAULT_ROTATION_SPEED, progress);
    }

    public static void helixRising(ServerLevel level, LivingEntity entity, ParticleOptions particle, float progress) {
        helixRising(level, entity, particle, progress, DEFAULT_ROTATION_SPEED);
    }

    public static void helixRising(ServerLevel level, LivingEntity entity, ParticleOptions particle, float progress,
                                   double rotationSpeed) {
        double scale = scaleOf(entity);
        int pointsPerStrand = Mth.clamp((int) Math.round(BASE_POINTS * scale), MIN_POINTS, MAX_POINTS);

        ParticleShapeUtil.helixRising(level, entity.position(), BASE_RADIUS * scale, BASE_HEIGHT * scale,
                STRANDS, pointsPerStrand, TURNS, particle, level.getGameTime() * rotationSpeed, progress);
    }
}
