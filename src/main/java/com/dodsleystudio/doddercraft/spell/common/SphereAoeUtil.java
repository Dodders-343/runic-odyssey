package com.dodsleystudio.doddercraft.spell.common;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SphereAoeUtil {

    /**
     * All block positions within {@code radius} of {@code center} (inclusive),
     * using a squared-distance sphere test.
     */
    public static Set<BlockPos> computeSpherePositions(BlockPos center, int radius) {
        Set<BlockPos> positions = new HashSet<>();
        int radiusSq = radius * radius;

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z <= radiusSq) {
                        positions.add(center.offset(x, y, z));
                    }
                }
            }
        }
        return positions;
    }

    /**
     * All entities of the given class within {@code radius} blocks of {@code center},
     * using an AABB broad-phase followed by an exact spherical distance check.
     */
    public static <T extends Entity> List<T> getEntitiesInSphere(ServerLevel level, Vec3 center, double radius, Class<T> entityClass) {
        AABB box = new AABB(
                center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius
        );

        double radiusSq = radius * radius;
        List<T> result = new ArrayList<>();

        for (T entity : level.getEntitiesOfClass(entityClass, box)) {
            if (entity.position().distanceToSqr(center) <= radiusSq) {
                result.add(entity);
            }
        }
        return result;
    }

    /** Convenience overload defaulting to {@link LivingEntity}. */
    public static List<LivingEntity> getLivingEntitiesInSphere(ServerLevel level, Vec3 center, double radius) {
        return getEntitiesInSphere(level, center, radius, LivingEntity.class);
    }
}