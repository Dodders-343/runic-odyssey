package com.dodsleystudio.runicodyssey.spell.storm_domain;

import com.dodsleystudio.runicodyssey.spell.common.summon.SummonUtil;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.UUID;

/**
 * A Breeze summoned by Summon Breeze. It runs on a brain rather than the goals the summon framework adds, so it has
 * its own ({@link SummonedBreezeAi}) that fights but never picks a target or wanders by itself.
 * <p>
 * The brain sets its target directly, without the target-change event the framework uses to stop summons attacking
 * their own side, so that rule is enforced here instead, in {@link #canAttack} and {@link #customServerAiStep}.
 * Targets chosen by the framework's goals reach the brain through {@link #setTarget}.
 */
public class SummonedBreeze extends Breeze {
    public static final int VANILLA_CHARGE_UP_TICKS = 15;

    // After this long without a line of sight it drops its target, and ignores it for a while. The framework's goals
    // don't need a line of sight, so they would hand the same target straight back.
    private static final int LOSE_SIGHT_TICKS = 60;
    private static final int IGNORE_TICKS = 100;

    private int shotsPerVolley = 1;
    private int chargeUpTicks = VANILLA_CHARGE_UP_TICKS;
    private float chargeDamage = 1.0F;

    private int unseenTicks;
    @Nullable
    private UUID ignoredTarget;
    private long ignoredUntil;

    public SummonedBreeze(EntityType<? extends SummonedBreeze> type, Level level) {
        super(type, level);
    }

    public void configure(float maxHealth, int shotsPerVolley, float chargeDamage, int chargeUpTicks, float scale) {
        this.chargeUpTicks = Math.max(1, chargeUpTicks);
        this.shotsPerVolley = Math.max(1, shotsPerVolley);
        this.chargeDamage = chargeDamage;

        AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(maxHealth);
        }
        setHealth(maxHealth);

        AttributeInstance size = getAttribute(Attributes.SCALE);
        if (size != null) {
            size.setBaseValue(scale);
        }
    }

    /** How many wind charges it fires together, in a fan, with each charge-up. */
    public int getShotsPerVolley() {
        return shotsPerVolley;
    }

    /** The time, in ticks, it charges before each volley. */
    public int getChargeUpTicks() {
        return chargeUpTicks;
    }

    /** The damage of each wind charge it fires. */
    public float getChargeDamage() {
        return chargeDamage;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ShotsPerVolley", shotsPerVolley);
        tag.putFloat("ChargeDamage", chargeDamage);
        tag.putInt("ChargeUpTicks", chargeUpTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ShotsPerVolley")) {
            shotsPerVolley = tag.getInt("ShotsPerVolley");
        }
        if (tag.contains("ChargeUpTicks")) {
            chargeUpTicks = tag.getInt("ChargeUpTicks");
        }
        if (tag.contains("ChargeDamage")) {
            chargeDamage = tag.getFloat("ChargeDamage");
        }
    }

    @Override
    protected Brain.Provider<Breeze> brainProvider() {
        return SummonedBreezeAi.provider();
    }

    @Override
    protected Brain<?> makeBrain(Dynamic<?> dynamic) {
        return SummonedBreezeAi.makeBrain(this, brainProvider().makeBrain(dynamic));
    }

    // The brain's fight is invisible to goals, so the follow goal would pull the Breeze away from its target. While
    // there is a target, this goal holds the movement and look flags so that the follow goal can't run.
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new HoldWhileFightingGoal(this));
    }

    private static final class HoldWhileFightingGoal extends Goal {
        private final SummonedBreeze breeze;

        private HoldWhileFightingGoal(SummonedBreeze breeze) {
            this.breeze = breeze;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return breeze.getTarget() != null;
        }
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

    // A vanilla Breeze only fights players and iron golems
    @Override
    public boolean canAttackType(EntityType<?> type) {
        return true;
    }

    // Never its owner or their other summons, whatever asks. The brain's own checks go through this too.
    @Override
    public boolean canAttack(LivingEntity target) {
        return !SummonUtil.areAllies(this, target) && !isIgnored(target) && super.canAttack(target);
    }

    private boolean isIgnored(LivingEntity target) {
        return target.getUUID().equals(ignoredTarget) && level().getGameTime() < ignoredUntil;
    }

    // The framework's goals choose targets with setTarget, but a Breeze reads its target from its brain
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target);

        if (target != null && canAttack(target)) {
            getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, target);
        } else {
            getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
    }

    @Override
    protected void customServerAiStep() {
        // A last guard before the brain acts, in case an allied target got into its memory some other way
        getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(target -> {
            if (SummonUtil.areAllies(this, target)) {
                getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
        });
        dropTargetOutOfSight();
        updateFollowSlide();
        super.customServerAiStep();
    }

    // The slide animation and its particles follow the SLIDING pose, which only the brain sets, for its own slides.
    // Following its owner is plain walking, so it gets the pose here while it moves, and loses it when it stops or a
    // fight starts, because every shot and slide needs it standing.
    private void updateFollowSlide() {
        Pose pose = getPose();
        if (pose != Pose.STANDING && pose != Pose.SLIDING) return; // Shooting, inhaling or jumping

        Brain<?> brain = getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
            // The brain's own slides keep a walk target while they run, so any other SLIDING is the follow slide
            if (pose == Pose.SLIDING && !brain.hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
                setPose(Pose.STANDING);
            }
            return;
        }

        boolean moving = onGround() && !isInWater() && !getNavigation().isDone();
        if (moving && pose == Pose.STANDING) {
            setPose(Pose.SLIDING);
        } else if (!moving && pose == Pose.SLIDING) {
            setPose(Pose.STANDING);
        }
    }

    // A Breeze doesn't walk round walls and its charges burst on them, so it lets go of a target it can't see and
    // goes back to following its owner
    private void dropTargetOutOfSight() {
        LivingEntity target = getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (target == null || hasLineOfSight(target)) {
            unseenTicks = 0;
            return;
        }

        if (++unseenTicks >= LOSE_SIGHT_TICKS) {
            ignoredTarget = target.getUUID();
            ignoredUntil = level().getGameTime() + IGNORE_TICKS;
            getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            unseenTicks = 0;
        }
    }
}
