package com.dodsleystudio.runicodyssey.spell.sculk_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class MobConfusionTracker {
    private record ConfusionTask(Mob mob, int endTick, int wanderIntervalTicks) {}

    private static final List<ConfusionTask> active = new ArrayList<>();
    private static int currentTick = 0;

    public static void startConfusion(Mob mob, int durationTicks, int wanderIntervalTicks) {
        active.removeIf(task -> task.mob() == mob); // don't stack duplicate tasks on the same mob
        active.add(new ConfusionTask(mob, currentTick + durationTicks, wanderIntervalTicks));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        currentTick++;
        if (active.isEmpty()) return;

        Iterator<ConfusionTask> it = active.iterator();
        while (it.hasNext()) {
            ConfusionTask task = it.next();
            Mob mob = task.mob();

            // Stop if the mob died, unloaded, or the effect naturally expired
            if (!mob.isAlive() || !mob.hasEffect(MobEffects.BLINDNESS) || currentTick >= task.endTick()) {
                it.remove();
                continue;
            }

            if (currentTick % task.wanderIntervalTicks() == 0) {
                wanderRandomly(mob);
            }
        }
    }

    @SubscribeEvent
    public static void onProjectileSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Projectile projectile)) return;
        if (!(projectile.getOwner() instanceof Mob shooter)) return;

        if (!isConfused(shooter)) return;

        applyRandomProjectileBias(projectile, shooter);
    }

    private static boolean isAerialOrAquatic(Mob mob) {
        return mob instanceof FlyingMob
                || mob instanceof FlyingAnimal
                || mob.getNavigation() instanceof WaterBoundPathNavigation
                || mob instanceof WaterAnimal;
    }

    private static void wanderRandomly(Mob mob) {
        mob.setTarget(null);

        if (mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
            mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }

        RandomSource random = mob.getRandom();
        double dx = (random.nextDouble() - 0.5) * 10;
        double dz = (random.nextDouble() - 0.5) * 10;
        double dy = isAerialOrAquatic(mob) ? (random.nextDouble() - 0.5) * 6 : 0;

        Vec3 wanderTarget = mob.position().add(dx, dy, dz);

        double speed = 1.0D;
        mob.getNavigation().moveTo(wanderTarget.x, wanderTarget.y, wanderTarget.z, speed);
    }

    private static boolean isConfused(Mob mob) {
        return active.stream().anyMatch(task -> task.mob() == mob);
    }

    private static void applyRandomProjectileBias(Projectile projectile, Mob shooter) {
        RandomSource random = shooter.getRandom();

        Vec3 currentMotion = projectile.getDeltaMovement();
        double speed = currentMotion.length();

        if (speed < 1.0E-5) return; // stationary/zero-velocity projectile, nothing to bias

        double biasStrength = 0.6D;
        double spread = 1.0D - biasStrength;

        double randX = (random.nextDouble() - 0.5) * spread * 2;
        double randY = (random.nextDouble() - 0.5) * spread * 2;
        double randZ = (random.nextDouble() - 0.5) * spread * 2;

        Vec3 biasedDirection = currentMotion.normalize()
                .scale(biasStrength)
                .add(randX, randY, randZ)
                .normalize()
                .scale(speed);

        projectile.setDeltaMovement(biasedDirection);

        // Some projectiles cache their own rotation separately from velocity
        // keep visual orientation in sync with the new trajectory
        projectile.setYRot((float) (Math.atan2(biasedDirection.x, biasedDirection.z) * (180D / Math.PI)));
        projectile.setXRot((float) (Math.atan2(biasedDirection.y, biasedDirection.horizontalDistance()) * (180D / Math.PI)));
    }
}