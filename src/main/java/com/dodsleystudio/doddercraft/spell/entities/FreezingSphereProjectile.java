package com.dodsleystudio.doddercraft.spell.entities;

import com.dodsleystudio.doddercraft.particle.ParticleEffectManager;
import com.dodsleystudio.doddercraft.particle.effect.HelixEffect;
import com.dodsleystudio.doddercraft.spell.ModSpellEntities;
import com.dodsleystudio.doddercraft.spell.events.FreezingSphereScheduler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FreezingSphereProjectile extends ThrowableItemProjectile {
    private double radius = 4.0;
    private int freezeIncrement = 4;
    private int sphereDuration = 140;

    private boolean triggered = false; // Prevents spawning the sphere twice

    public FreezingSphereProjectile(EntityType<? extends FreezingSphereProjectile> type, Level level) {
        super(type, level);
    }

    public FreezingSphereProjectile(Level level, LivingEntity shooter, double radius, int freezeIncrement, int sphereDuration) {
        super(ModSpellEntities.FREEZING_SPHERE_PROJECTILE.get(), shooter, level);
        this.radius = radius;
        this.freezeIncrement = freezeIncrement;
        this.sphereDuration = sphereDuration;

    }

    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    @Override
    public void tick() {
        super.tick();

        if (!triggered && (level() instanceof ServerLevel level) && this.isInWater()) {
            trigger(level, position());
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (!(level() instanceof ServerLevel level)) return;
        if (triggered) return;

        trigger(level, result.getLocation());
    }

    private void trigger(ServerLevel level, Vec3 origin) {
        triggered = true;

        FreezingSphereScheduler.spawnSphere(level, origin, radius, sphereDuration, freezeIncrement);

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

        discard();
    }
}