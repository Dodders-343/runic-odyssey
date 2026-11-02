package com.dodsleystudio.runicodyssey.spell.common.summon;

import com.dodsleystudio.runicodyssey.spell.common.SafeSpotUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class FollowSummonerGoal extends Goal {
    private final Mob mob;
    private final double speed;
    private final float startDistance;
    private final float stopDistance;
    private final float teleportDistance;

    private ServerPlayer owner;
    private int timeToRecalculatePath;

    public FollowSummonerGoal(Mob mob, double speed, float startDistance, float stopDistance, float teleportDistance) {
        this.mob = mob;
        this.speed = speed;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        this.teleportDistance = teleportDistance;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        ServerPlayer candidate = SummonUtil.getOwner(mob);
        if (candidate == null || candidate.isSpectator() || candidate.level() != mob.level()) return false;
        if (mob.distanceToSqr(candidate) < startDistance * startDistance) return false;

        owner = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return owner != null && owner.isAlive() && owner.level() == mob.level()
                && !mob.getNavigation().isDone()
                && mob.distanceToSqr(owner) > stopDistance * stopDistance;
    }

    @Override
    public void start() {
        timeToRecalculatePath = 0;
    }

    @Override
    public void stop() {
        owner = null;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        mob.getLookControl().setLookAt(owner, 10.0F, mob.getMaxHeadXRot());

        if (--timeToRecalculatePath > 0) return;
        timeToRecalculatePath = adjustedTickDelay(10);

        if (mob.distanceToSqr(owner) >= teleportDistance * teleportDistance) {
            teleportToOwner();
        } else {
            mob.getNavigation().moveTo(owner, speed);
        }
    }

    private void teleportToOwner() {
        BlockPos spot = SafeSpotUtil.findNear((ServerLevel) mob.level(), mob, owner.blockPosition());
        if (spot == null) return;

        mob.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, mob.getYRot(), mob.getXRot());
        mob.getNavigation().stop();
    }
}
