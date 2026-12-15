package com.dodsleystudio.runicodyssey.spell.storm_domain;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * A Breeze's wind charge with its damage set by the spell's power instead of vanilla's fixed 1.
 * <p>
 * It is the same entity type as the vanilla charge, so it looks and flies the same and needs no registration of its
 * own. The damage is only held on the server, so a charge that is saved and reloaded in flight falls back to 1.
 * Nothing else about it differs: the push and the burst come from vanilla's explosion.
 */
public class SummonedBreezeWindCharge extends BreezeWindCharge {
    private static final float VANILLA_DAMAGE = 1.0F;

    private final float damage;

    public SummonedBreezeWindCharge(Breeze breeze, Level level, float damage) {
        super(breeze, level);
        this.damage = damage;
    }

    // Vanilla's hit, with the damage taken from the spell. Its parent hardcodes 1, and a second hit afterwards would
    // be swallowed by the target's brief invulnerability, so the whole hit is done here.
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (level().isClientSide || damage == VANILLA_DAMAGE) {
            super.onHitEntity(result);
            return;
        }

        LivingEntity thrower = getOwner() instanceof LivingEntity living ? living : null;
        Entity entity = result.getEntity();
        if (thrower != null) {
            thrower.setLastHurtMob(entity);
        }

        DamageSource source = damageSources().windCharge(this, thrower);
        if (entity.hurt(source, damage) && entity instanceof LivingEntity victim) {
            EnchantmentHelper.doPostAttackEffects((ServerLevel) level(), victim, source);
        }
        explode(position());
    }
}
