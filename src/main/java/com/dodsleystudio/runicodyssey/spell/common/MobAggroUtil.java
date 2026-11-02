package com.dodsleystudio.runicodyssey.spell.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class MobAggroUtil {
    public static void alertNearbyIronGolems(ServerLevel level, LivingEntity target, double alertRadius) {
        AABB alertBox = target.getBoundingBox().inflate(alertRadius);

        List<IronGolem> golems = level.getEntitiesOfClass(IronGolem.class, alertBox);

        for (IronGolem golem : golems) {
            if (golem.getTarget() == null) {
                golem.setTarget(target);
            }
        }
    }
}
