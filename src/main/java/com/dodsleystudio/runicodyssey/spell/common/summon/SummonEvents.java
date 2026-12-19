package com.dodsleystudio.runicodyssey.spell.common.summon;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class SummonEvents {

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
        if (!SummonUtil.isSummon(mob)) return;

        SummonTracker.register(mob);
        SummonGoals.apply(mob);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        if (victim.level().isClientSide() || attacker == null) return;

        if (SummonUtil.areAllies(victim, attacker)) {
            // Summons never hurt their owner or each other, but an owner can still hurt their own summons
            if (!(attacker instanceof Player && SummonUtil.isSummon(victim))) {
                event.setCanceled(true);
            }
            return;
        }

        // An attack on a summon counts as an attack on its owner, which their other summons already respond to
        if (attacker instanceof LivingEntity livingAttacker && SummonUtil.isSummon(victim)) {
            ServerPlayer owner = SummonUtil.getOwner(victim);
            if (owner != null) {
                owner.setLastHurtByMob(livingAttacker);
            }
        }
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Mob victim) || victim.level().isClientSide()) return;
        if (!(victim instanceof Enemy) || event.getNewDamage() <= 0.0F) return;

        if (event.getSource().getEntity() instanceof Mob attacker && SummonUtil.isSummon(attacker)
                && attacker.isAlive() && !SummonUtil.areAllies(victim, attacker)) {
            victim.setTarget(attacker);
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity newTarget = event.getNewAboutToBeSetTarget();
        if (newTarget != null && SummonUtil.isSummon(event.getEntity()) && SummonUtil.areAllies(event.getEntity(), newTarget)) {
            event.setCanceled(true);
        }

        // Iron golems attack anything that counts as a monster, which would include a summoned monster
        if (newTarget != null && event.getEntity() instanceof IronGolem && SummonUtil.isSummon(newTarget)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SummonTracker.dismissAll(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SummonTracker.dismissAll(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SummonTracker.dismissAll(player.getUUID());
        }
    }
}
