package com.dodsleystudio.runicodyssey.spell.common;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ConeAoeUtil {

    private ConeAoeUtil() {}

    public static List<BlockPos> positionsInCone(Vec3 origin, Vec3 direction, double range, double halfAngleDegrees) {
        Vec3 look = direction.normalize();
        double coneHalfAngleCos = Math.cos(Math.toRadians(halfAngleDegrees));
        double rangeSq = range * range;
        int r = (int) Math.ceil(range);
        BlockPos center = BlockPos.containing(origin);

        List<BlockPos> positions = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            double dx = pos.getX() + 0.5 - origin.x;
            double dy = pos.getY() + 0.5 - origin.y;
            double dz = pos.getZ() + 0.5 - origin.z;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > rangeSq || distSq < 0.01) continue;

            double dot = new Vec3(dx, dy, dz).normalize().dot(look); // cosine of the angle, pitch included
            if (dot >= coneHalfAngleCos) {
                positions.add(pos.immutable());
            }
        }
        return positions;
    }

    public static List<LivingEntity> livingEntitiesInCone(ServerLevel level, Vec3 origin, Vec3 direction, double range,
                                                          double halfAngleDegrees, Predicate<LivingEntity> filter) {
        Vec3 look = direction.normalize();
        double coneHalfAngleCos = Math.cos(Math.toRadians(halfAngleDegrees));
        double rangeSq = range * range;

        AABB searchBox = new AABB(origin.subtract(range, range, range), origin.add(range, range, range));
        List<LivingEntity> inCone = new ArrayList<>();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, searchBox, filter)) {
            Vec3 toEntity = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin);
            double distSq = toEntity.lengthSqr();
            if (distSq < 0.01 || distSq > rangeSq) continue;

            if (toEntity.normalize().dot(look) >= coneHalfAngleCos) {
                inCone.add(target);
            }
        }
        return inCone;
    }
}
