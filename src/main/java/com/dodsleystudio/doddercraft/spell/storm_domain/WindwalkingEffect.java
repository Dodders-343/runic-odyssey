package com.dodsleystudio.doddercraft.spell.storm_domain;


import com.dodsleystudio.doddercraft.particle.ParticleShapeUtil;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class WindwalkingEffect extends MobEffect {
    private static final int HELIX_DURATION_TICKS = 20;
    private static final double HELIX_RADIUS = 0.75;
    private static final double HELIX_DEPTH = 1.5;
    private static final int HELIX_STRANDS = 3;
    private static final int HELIX_MAX_POINTS = 15;
    private static final double HELIX_TURNS = 1.5;

    private static final int GUST_CLUSTER_PARTICLES_PER_TICK = 4;
    private static final double GUST_CLUSTER_JITTER_RADIUS = 0.5D;

    private static final int WHIRLWIND_SOUND_INTERVAL_TICKS = 10;

    public WindwalkingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x87CEFA);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true; // every tick
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel level && entity instanceof Player player) {
            if (!player.onGround() && player.getAbilities().flying) {
                spawnParticleWhirlwind(level, entity);

                if (entity.tickCount % WHIRLWIND_SOUND_INTERVAL_TICKS == 0) {
                    level.playSound(
                            null,
                            entity.getX(), entity.getY(), entity.getZ(),
                            SoundEvents.BREEZE_WHIRL, SoundSource.PLAYERS,
                            0.6F, SoundShapeUtil.randomPitch(level)
                    );
                }
            }
        }

        return true;
    }

    private void spawnParticleWhirlwind(ServerLevel level, LivingEntity entity) {
        int tick = entity.tickCount % HELIX_DURATION_TICKS;
        float progress = tick / (float) HELIX_DURATION_TICKS;

        Vec3 waist = entity.position().add(0, entity.getBbHeight() * 0.25, 0);

        ParticleShapeUtil.helixFalling(
                level, waist, HELIX_RADIUS, HELIX_DEPTH,
                HELIX_STRANDS, HELIX_MAX_POINTS, HELIX_TURNS,
                ParticleTypes.SMALL_GUST, level.getGameTime() * 0.1D, progress
        );

        spawnCentralGustCluster(level, waist);
    }

    private void spawnCentralGustCluster(ServerLevel level, Vec3 waist) {
        RandomSource random = level.getRandom();

        for (int i = 0; i < GUST_CLUSTER_PARTICLES_PER_TICK; i++) {
            double offsetX = (random.nextDouble() - 0.5) * 2.0 * GUST_CLUSTER_JITTER_RADIUS;
            double offsetZ = (random.nextDouble() - 0.5) * 2.0 * GUST_CLUSTER_JITTER_RADIUS;
            double offsetY = random.nextDouble() * -HELIX_DEPTH;

            double x = waist.x + offsetX;
            double y = waist.y + offsetY;
            double z = waist.z + offsetZ;

            level.sendParticles(ParticleTypes.SMALL_GUST, x, y, z, 1, 0, 0, 0, 0);
        }
    }
}
