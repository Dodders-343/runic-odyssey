package com.dodsleystudio.runicodyssey.spell.common.summon;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import java.util.EnumSet;

public class SummonerDefenseGoal extends TargetGoal {
    private final boolean retaliate;
    private LivingEntity candidate;
    private int lastTimestamp;

    // retaliate: go after whoever hurt the summoner. Otherwise: go after whatever the summoner is attacking.
    public SummonerDefenseGoal(Mob mob, boolean retaliate) {
        super(mob, false);
        this.retaliate = retaliate;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        ServerPlayer owner = SummonUtil.getOwner(mob);
        if (owner == null || owner.level() != mob.level()) return false;

        candidate = retaliate ? owner.getLastHurtByMob() : owner.getLastHurtMob();
        int timestamp = retaliate ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();

        return timestamp != lastTimestamp
                && candidate != null
                && !SummonUtil.areAllies(mob, candidate)
                && canAttack(candidate, TargetingConditions.DEFAULT);
    }

    @Override
    public void start() {
        ServerPlayer owner = SummonUtil.getOwner(mob);
        if (owner != null) {
            lastTimestamp = retaliate ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
        }
        mob.setTarget(candidate);
        super.start();
    }
}
