package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.particle.ParticleEffectManager;
import com.dodsleystudio.runicodyssey.particle.effect.HelixEffect;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FreezingSphereProjectile extends Fireball {

    private static final int MAX_LIFETIME_TICKS = 200;
    private static final int DESTROY_BLOCK_EFFECT_EVENT = 2001;

    private double radius = 4.0;
    private int freezeIncrement = 4;
    private int sphereDuration = 140;

    public FreezingSphereProjectile(EntityType<? extends FreezingSphereProjectile> type, Level level) {
        super(type, level);
        setItem(new ItemStack(Items.SNOWBALL));
    }

    public FreezingSphereProjectile(Level level, LivingEntity shooter, Vec3 direction, double radius,
                                    int freezeIncrement, int sphereDuration) {
        super(ModSpellEntities.FREEZING_SPHERE_PROJECTILE.get(), shooter, direction, level);
        setItem(new ItemStack(Items.SNOWBALL));
        this.radius = radius;
        this.freezeIncrement = freezeIncrement;
        this.sphereDuration = sphereDuration;
    }

    @Override
    public void tick() {
        super.tick();

        if (!(level() instanceof ServerLevel level) || isRemoved()) return;

        if (isInWater()) {
            trigger(level, position());
        } else if (tickCount > MAX_LIFETIME_TICKS) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel level)) return;
        if (result instanceof EntityHitResult entityHit && ownedBy(entityHit.getEntity())) return;

        trigger(level, result.getLocation());
    }

    private void trigger(ServerLevel level, Vec3 origin) {
        if (isRemoved()) return;

        FreezingSphereTracker.spawnSphere(level, origin, radius, sphereDuration, freezeIncrement,
                getOwner() != null ? getOwner().getUUID() : null);

        // Upper half: rises from the impact point to +radius
        ParticleEffectManager.register(new HelixEffect(
                level, origin, radius, radius, 3, 12,
                2.0, ParticleTypes.SNOWFLAKE, 0.3, 20
        ));
        // Lower half: falls from the impact point down to -radius.
        ParticleEffectManager.register(new HelixEffect(
                level, origin.subtract(0, radius, 0), radius, radius, 3, 12,
                2.0, ParticleTypes.SNOWFLAKE, 0.3, 20, true
        ));

        level.levelEvent(DESTROY_BLOCK_EFFECT_EVENT, BlockPos.containing(origin), Block.getId(Blocks.ICE.defaultBlockState()));
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SNOWFLAKE;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !(target instanceof FreezingSphereProjectile);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("Radius", radius);
        tag.putInt("FreezeIncrement", freezeIncrement);
        tag.putInt("SphereDuration", sphereDuration);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Radius")) this.radius = tag.getDouble("Radius");
        if (tag.contains("FreezeIncrement")) this.freezeIncrement = tag.getInt("FreezeIncrement");
        if (tag.contains("SphereDuration")) this.sphereDuration = tag.getInt("SphereDuration");
    }
}
