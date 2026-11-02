package com.dodsleystudio.runicodyssey.spell.frost_domain;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SummonedSnowGolem extends SnowGolem {
    private float snowballDamage;
    private int freezeTicks;

    public SummonedSnowGolem(EntityType<? extends SummonedSnowGolem> type, Level level) {
        super(type, level);
    }

    public void configure(float maxHealth, float snowballDamage, int freezeTicks) {
        this.snowballDamage = snowballDamage;
        this.freezeTicks = freezeTicks;

        AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(maxHealth);
        }
        setHealth(maxHealth);
    }

    // No vanilla hostility: what a summon attacks is decided by the summoning framework's goals. Wandering sits below
    // following the summoner, so it never pulls the golem away from them.
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RangedAttackGoal(this, 1.25D, 20, 10.0F));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0D, 1.0000001E-5F));
        goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        FrostSnowball snowball = new FrostSnowball(level(), this, snowballDamage, freezeTicks);

        double aimY = target.getEyeY() - 1.1D;
        double dx = target.getX() - getX();
        double dy = aimY - snowball.getY();
        double dz = target.getZ() - getZ();
        double arc = Math.sqrt(dx * dx + dz * dz) * 0.2D;

        snowball.shoot(dx, dy + arc, dz, 1.6F, 12.0F);
        playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.4F / (getRandom().nextFloat() * 0.4F + 0.8F));
        level().addFreshEntity(snowball);
    }

    // Rain no longer hurts them, but standing in water still does
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) && !isInWaterOrBubble()) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean readyForShearing() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("SnowballDamage", snowballDamage);
        tag.putInt("FreezeTicks", freezeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        snowballDamage = tag.getFloat("SnowballDamage");
        freezeTicks = tag.getInt("FreezeTicks");
    }
}
