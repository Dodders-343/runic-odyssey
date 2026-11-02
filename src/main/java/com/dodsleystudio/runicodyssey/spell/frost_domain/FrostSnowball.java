package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.spell.common.summon.SummonUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class FrostSnowball extends Snowball {
    private float damage;
    private int freezeTicks;

    public FrostSnowball(EntityType<? extends FrostSnowball> type, Level level) {
        super(type, level);
    }

    public FrostSnowball(Level level, LivingEntity shooter, float damage, int freezeTicks) {
        super(ModSpellEntities.FROST_SNOWBALL.get(), level);
        setOwner(shooter);
        setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
        this.damage = damage;
        this.freezeTicks = freezeTicks;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        Entity shooter = getOwner();
        return super.canHitEntity(target) && !(shooter != null && SummonUtil.areAllies(shooter, target));
    }

    // Replaces the vanilla snowball hit: the damage comes from the golem's power, and the summoner gets the credit
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (level().isClientSide() || !(result.getEntity() instanceof LivingEntity target)) return;

        // The golem is named as the attacker, so the target turns on the golem exactly as it would for a vanilla one
        Entity shooter = getOwner();
        target.hurt(damageSources().thrown(this, shooter), damage);

        // Hostile mobs are pointed at the golem directly rather than relying on their own retaliation goals
        if (target instanceof Mob mob && mob instanceof Enemy && shooter instanceof LivingEntity golem
                && !SummonUtil.areAllies(mob, golem)) {
            mob.setTarget(golem);
        }

        // Kill XP and loot still go to the summoner
        ServerPlayer summoner = shooter != null ? SummonUtil.getOwner(shooter) : null;
        if (summoner != null) {
            target.setLastHurtByPlayer(summoner);
        }

        if (target.canFreeze()) {
            FrostDomainUtil.applyArtificialFreeze(target, freezeTicks);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
        tag.putInt("FreezeTicks", freezeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("Damage");
        freezeTicks = tag.getInt("FreezeTicks");
    }
}
