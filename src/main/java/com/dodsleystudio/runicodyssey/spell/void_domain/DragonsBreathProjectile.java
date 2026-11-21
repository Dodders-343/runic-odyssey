package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class DragonsBreathProjectile extends AbstractHurtingProjectile {

    private static final int MAX_LIFETIME_TICKS = 200;

    private static final float BASE_START_RADIUS = 3.0F;
    private static final float BASE_MAX_RADIUS = 7.0F;
    static final int CLOUD_DURATION = 600;
    private static final int BASE_HARM_AMPLIFIER = 0;
    private static final int MAX_HARM_AMPLIFIER = 2;

    private static final double SPLASH_RANGE_SQR = 16.0;
    private static final int DRAGON_FIREBALL_SPLASH_EVENT = 2006;

    private int power = 1;

    public DragonsBreathProjectile(EntityType<? extends DragonsBreathProjectile> type, Level level) {
        super(type, level);
    }

    public DragonsBreathProjectile(Level level, LivingEntity shooter, Vec3 direction, int power) {
        super(ModSpellEntities.DRAGONS_BREATH_PROJECTILE.get(), shooter, direction, level);
        this.power = power;
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide && tickCount > MAX_LIFETIME_TICKS) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel level)) return;
        if (result instanceof EntityHitResult entityHit && ownedBy(entityHit.getEntity())) return;

        spawnCloud(level);
    }

    // The radius the cloud grows to by the time it fades
    static float getMaxRadius(int power) {
        return BASE_MAX_RADIUS + (power - 1);
    }

    static int getHarmAmplifier(int power) {
        return Math.min(BASE_HARM_AMPLIFIER + (power - 1) / 3, MAX_HARM_AMPLIFIER);
    }

    private void spawnCloud(ServerLevel level) {
        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.0, 2.0, 4.0));

        float bonus = power - 1;
        int harmAmplifier = getHarmAmplifier(power);

        AreaEffectCloud cloud = new AreaEffectCloud(level, getX(), getY(), getZ());
        if (getOwner() instanceof LivingEntity owner) {
            cloud.setOwner(owner);
        }
        cloud.setParticle(ParticleTypes.DRAGON_BREATH);
        cloud.setRadius(BASE_START_RADIUS + bonus);
        cloud.setDuration(CLOUD_DURATION);
        cloud.setRadiusPerTick((getMaxRadius(power) - cloud.getRadius()) / cloud.getDuration());
        cloud.addEffect(new MobEffectInstance(MobEffects.HARM, 1, harmAmplifier));

        for (LivingEntity living : nearby) {
            if (distanceToSqr(living) < SPLASH_RANGE_SQR) {
                cloud.setPos(living.getX(), living.getY(), living.getZ());
                break;
            }
        }

        level.levelEvent(DRAGON_FIREBALL_SPLASH_EVENT, blockPosition(), isSilent() ? -1 : 1);
        level.addFreshEntity(cloud);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.DRAGON_BREATH;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !(target instanceof DragonsBreathProjectile);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Power", power);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.power = Math.max(1, tag.getInt("Power"));
    }
}
