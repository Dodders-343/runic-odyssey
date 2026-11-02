package com.dodsleystudio.runicodyssey.spell.common.summon;

import com.dodsleystudio.runicodyssey.spell.common.EntityLookupUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

public class HuntAssignedTargetGoal extends TargetGoal {
    private static final double MAX_HUNT_DISTANCE = 32.0D;

    private LivingEntity assigned;

    public HuntAssignedTargetGoal(Mob mob) {
        super(mob, false);
        setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        assigned = resolveAssigned();
        return assigned != null;
    }

    @Override
    public void start() {
        mob.setTarget(assigned);
        super.start();
    }

    @Override
    public boolean canContinueToUse() {
        assigned = resolveAssigned();
        return assigned != null && mob.getTarget() == assigned;
    }

    // A target that died or got away is forgotten for good, and the summon goes back to following its owner
    private LivingEntity resolveAssigned() {
        Optional<UUID> id = SummonUtil.getData(mob).flatMap(SummonData::hostileTarget);
        if (id.isEmpty()) return null;

        LivingEntity target = EntityLookupUtil.resolveLivingEntity(id.get());
        if (target == null || !target.isAlive() || target.level() != mob.level()
                || mob.distanceToSqr(target) > MAX_HUNT_DISTANCE * MAX_HUNT_DISTANCE) {
            SummonUtil.clearHostileTarget(mob);
            if (mob.getTarget() != null && !mob.getTarget().isAlive()) mob.setTarget(null);
            return null;
        }
        return target;
    }
}
