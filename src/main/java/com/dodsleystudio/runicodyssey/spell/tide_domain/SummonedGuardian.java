package com.dodsleystudio.runicodyssey.spell.tide_domain;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A Guardian summoned by Summon Guardians. It keeps all of a Guardian's own behaviour, its beam, thorns and
 * flopping out of water, and only loses what chooses its targets: the summon framework does that instead.
 */
public class SummonedGuardian extends Guardian {
    public static final int VANILLA_ATTACK_TICKS = 80;

    // The beam's animation runs on the client from the same duration, so it has to be synced
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICKS =
            SynchedEntityData.defineId(SummonedGuardian.class, EntityDataSerializers.INT);

    public SummonedGuardian(EntityType<? extends SummonedGuardian> type, Level level) {
        super(type, level);
    }

    public void configure(float maxHealth, float attackDamage, int attackTicks, float scale) {
        entityData.set(DATA_ATTACK_TICKS, Math.max(1, attackTicks));

        AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(maxHealth);
        }
        setHealth(maxHealth);

        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.setBaseValue(attackDamage);
        }

        AttributeInstance size = getAttribute(Attributes.SCALE);
        if (size != null) {
            size.setBaseValue(scale);
        }
    }

    /** The time, in ticks, its beam takes to charge before it hits. */
    @Override
    public int getAttackDuration() {
        return entityData.get(DATA_ATTACK_TICKS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ATTACK_TICKS, VANILLA_ATTACK_TICKS);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AttackTicks", getAttackDuration());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("AttackTicks")) {
            entityData.set(DATA_ATTACK_TICKS, tag.getInt("AttackTicks"));
        }
    }

    // A Guardian goes for players, squid and axolotls by itself. What a summon attacks is decided by the framework.
    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.removeAllGoals(goal -> true);
    }

    // === Not a monster, as far as the world is concerned ===

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    // A nearby monster stops players sleeping
    @Override
    public boolean isPreventingPlayerRest(Player player) {
        return false;
    }
}
