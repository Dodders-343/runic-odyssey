package com.dodsleystudio.runicodyssey.spell.storm_domain;

import com.dodsleystudio.runicodyssey.spell.common.summon.SummonUtil;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.breeze.BreezeAi;
import net.minecraft.world.entity.monster.breeze.LongJump;
import net.minecraft.world.entity.monster.breeze.Shoot;
import net.minecraft.world.entity.monster.breeze.ShootWhenStuck;
import net.minecraft.world.entity.monster.breeze.Slide;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;

import java.util.List;
import java.util.Set;

/**
 * The brain of a summoned Breeze: the vanilla Breeze's fighting behaviours, without the parts that choose what to
 * fight or where to wander. Targets come from the summon framework instead, and movement from its follow goal.
 * <p>
 * There is no attack sensor, so nothing nearby is picked as a target, and the idle activity only carries out the
 * slides that the fight activity starts.
 */
final class SummonedBreezeAi {
    // Vanilla's list minus BREEZE_ATTACK_ENTITY_SENSOR and NEAREST_PLAYERS, which only feed its own target choice
    private static final List<SensorType<? extends Sensor<? super Breeze>>> SENSOR_TYPES = ImmutableList.of(
            SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY);

    // Vanilla's list unchanged: the behaviours below read and write these
    private static final List<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
            MemoryModuleType.LOOK_TARGET,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_ATTACKABLE,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
            MemoryModuleType.ATTACK_TARGET,
            MemoryModuleType.WALK_TARGET,
            MemoryModuleType.BREEZE_JUMP_COOLDOWN,
            MemoryModuleType.BREEZE_JUMP_INHALING,
            MemoryModuleType.BREEZE_SHOOT,
            MemoryModuleType.BREEZE_SHOOT_CHARGING,
            MemoryModuleType.BREEZE_SHOOT_RECOVERING,
            MemoryModuleType.BREEZE_SHOOT_COOLDOWN,
            MemoryModuleType.BREEZE_JUMP_TARGET,
            MemoryModuleType.BREEZE_LEAVING_WATER,
            MemoryModuleType.HURT_BY,
            MemoryModuleType.HURT_BY_ENTITY,
            MemoryModuleType.PATH);

    // The same as the summon framework's hunt goal. Vanilla drops a target beyond 16 blocks or out of sight, which
    // would drop every target the framework hands it from a bit further away, over and over.
    private static final double MAX_TARGET_DISTANCE = 32.0D;

    private static final long VANILLA_RECOVER_TICKS = 4L;
    private static final double FAN_SPACING_DEGREES = 10.0D;

    // Surrounded: this many enemies this close
    private static final int CROWD_SIZE = 2;
    private static final double CROWD_RADIUS = 3.0D;

    private SummonedBreezeAi() {}

    /**
     * Vanilla's shot, firing the whole volley at once in a fan centred on the target. A volley of one is vanilla's
     * shot. While surrounded it doesn't shoot, so the jump behaviour, which needs no shot ready, can take over.
     */
    private static final class VolleyShoot extends Shoot {
        private final SummonedBreeze breeze;

        // Vanilla's run fits one shot, but a shorter charge-up would fit a second, so the run ends after the recovery
        private boolean fired;

        private VolleyShoot(SummonedBreeze breeze) {
            this.breeze = breeze;
        }

        @Override
        protected void start(ServerLevel level, Breeze entity, long gameTime) {
            super.start(level, entity, gameTime);
            fired = false;
            entity.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_CHARGING, Unit.INSTANCE, breeze.getChargeUpTicks());
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, Breeze owner) {
            if (isSurrounded()) {
                owner.getBrain().eraseMemory(MemoryModuleType.BREEZE_SHOOT);
                return false;
            }
            return super.checkExtraStartConditions(level, owner);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, Breeze entity, long gameTime) {
            boolean recovering = entity.getBrain().hasMemoryValue(MemoryModuleType.BREEZE_SHOOT_RECOVERING);
            return !isSurrounded() && (!fired || recovering) && super.canStillUse(level, entity, gameTime);
        }

        private boolean isSurrounded() {
            int enemies = 0;
            for (LivingEntity other : breeze.level().getEntitiesOfClass(LivingEntity.class,
                    breeze.getBoundingBox().inflate(CROWD_RADIUS), this::countsAsEnemy)) {
                if (breeze.distanceToSqr(other) <= CROWD_RADIUS * CROWD_RADIUS && ++enemies >= CROWD_SIZE) {
                    return true;
                }
            }
            return false;
        }

        private boolean countsAsEnemy(LivingEntity other) {
            return other != breeze && other.isAlive() && (other instanceof Enemy || other instanceof Player)
                    && !SummonUtil.areAllies(breeze, other);
        }

        // Vanilla's tick with its own charges. Shoot keeps its timings private, so they are repeated here.
        @Override
        protected void tick(ServerLevel level, Breeze owner, long gameTime) {
            Brain<Breeze> brain = owner.getBrain();
            LivingEntity target = brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
            if (target == null) return;

            owner.lookAt(EntityAnchorArgument.Anchor.EYES, target.position());
            if (brain.hasMemoryValue(MemoryModuleType.BREEZE_SHOOT_CHARGING)
                    || brain.hasMemoryValue(MemoryModuleType.BREEZE_SHOOT_RECOVERING)) {
                return;
            }

            brain.setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_RECOVERING, Unit.INSTANCE, VANILLA_RECOVER_TICKS);
            fired = true;
            if (isFacingTarget(owner, target)) {
                double dx = target.getX() - owner.getX();
                double dy = target.getY(target.isPassenger() ? 0.8D : 0.3D) - owner.getY(0.5D);
                double dz = target.getZ() - owner.getZ();
                float inaccuracy = (float) (5 - level.getDifficulty().getId() * 4);

                owner.playSound(SoundEvents.BREEZE_SHOOT, 1.5F, 1.0F);
                int shots = breeze.getShotsPerVolley();
                for (int i = 0; i < shots; i++) {
                    // Turned about the vertical axis, so each charge keeps its height
                    double angle = Math.toRadians((i - (shots - 1) / 2.0D) * FAN_SPACING_DEGREES);
                    double cos = Math.cos(angle);
                    double sin = Math.sin(angle);

                    SummonedBreezeWindCharge charge = new SummonedBreezeWindCharge(owner, level, breeze.getChargeDamage());
                    charge.shoot(dx * cos - dz * sin, dy, dx * sin + dz * cos, 0.7F, inaccuracy);
                    level.addFreshEntity(charge);
                }
            }
        }
    }

    static Brain.Provider<Breeze> provider() {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
    }

    static Brain<?> makeBrain(SummonedBreeze breeze, Brain<Breeze> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim(0.8F), new LookAtTargetSink(45, 90)));

        // The fight only picks a slide spot and stores it as the walk target. IDLE is where the Breeze slides there
        // and readies its next shot on arrival.
        brain.addActivity(Activity.IDLE, ImmutableList.of(Pair.of(0, new BreezeAi.SlideToTargetSink(20, 40))));

        // The same behaviours as vanilla's fight activity, which runs only while there is an attack target
        brain.addActivityWithConditions(
                Activity.FIGHT,
                ImmutableList.of(
                        // The last argument turns off vanilla's "tired of reaching the target" rule. It reads a timestamp
                        // left by any slide that couldn't path to its spot, which can go stale and drop every target.
                        Pair.of(0, StopAttackingIfTargetInvalid.create(
                                target -> breeze.distanceToSqr(target) > MAX_TARGET_DISTANCE * MAX_TARGET_DISTANCE,
                                (mob, target) -> {}, false)),
                        Pair.of(1, new VolleyShoot(breeze)),
                        Pair.of(2, new LongJump()),
                        Pair.of(3, new ShootWhenStuck()),
                        Pair.of(4, new Slide())),
                ImmutableSet.of(
                        Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
                        Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT)));

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
}
