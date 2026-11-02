package com.dodsleystudio.runicodyssey.spell.common.summon;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

public final class SummonGoals {
    private SummonGoals() {}

    private static boolean isHostileToSummonerSide(Mob summon, Mob candidate) {
        LivingEntity victim = candidate.getTarget();
        return victim != null && !SummonUtil.areAllies(summon, candidate) && SummonUtil.areAllies(summon, victim);
    }

    // Goals are not saved with an entity, so this runs every time a summon joins a level and must be safe to repeat
    public static void apply(Mob mob) {
        boolean applied = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof FollowSummonerGoal);
        if (applied) return;

        mob.goalSelector.addGoal(6, new FollowSummonerGoal(mob, 1.2D, 7.0F, 2.0F, 20.0F));
        mob.targetSelector.addGoal(1, new HuntAssignedTargetGoal(mob));
        mob.targetSelector.addGoal(2, new SummonerDefenseGoal(mob, true));
        mob.targetSelector.addGoal(3, new SummonerDefenseGoal(mob, false));

        // Anything that has turned on the owner or one of their summons is a target, wherever it came from
        mob.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(mob, Mob.class, 10, false, false,
                candidate -> candidate instanceof Mob hostile && isHostileToSummonerSide(mob, hostile)));
    }
}
