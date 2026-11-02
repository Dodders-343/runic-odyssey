package com.dodsleystudio.runicodyssey.spell.common;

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
    public static Set<BlockPos> computeSpherePositions(Vec3 center, double radius) {
        Set<BlockPos> positions = new HashSet<>();
        double radiusSq = radius * radius;

        BlockPos min = BlockPos.containing(center.subtract(radius, radius, radius));
        BlockPos max = BlockPos.containing(center.add(radius, radius, radius));

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (pos.getCenter().distanceToSqr(center) <= radiusSq) {
                positions.add(pos.immutable());
            }
        }
        return positions;
    }

    public static List<LivingEntity> getLivingEntitiesTouchingSphere(ServerLevel level, Vec3 center, double radius) {
        double radiusSq = radius * radius;
        List<LivingEntity> result = new ArrayList<>();

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius))) {
            if (distanceSqrToBox(entity.getBoundingBox(), center) <= radiusSq) {
                result.add(entity);
            }
        }
        return result;
    }

    public static double fractionOfBoxInside(AABB box, Vec3 center, double radius) {
        int samplesPerAxis = 4;
        double radiusSq = radius * radius;
        int inside = 0;

        for (int x = 0; x < samplesPerAxis; x++) {
            for (int y = 0; y < samplesPerAxis; y++) {
                for (int z = 0; z < samplesPerAxis; z++) {
                    Vec3 sample = new Vec3(
                            box.minX + box.getXsize() * (x + 0.5) / samplesPerAxis,
                            box.minY + box.getYsize() * (y + 0.5) / samplesPerAxis,
                            box.minZ + box.getZsize() * (z + 0.5) / samplesPerAxis
                    );
                    if (sample.distanceToSqr(center) <= radiusSq) {
                        inside++;
                    }
                }
            }
        }
        return inside / (double) (samplesPerAxis * samplesPerAxis * samplesPerAxis);
    }

    private static double distanceSqrToBox(AABB box, Vec3 point) {
        double dx = Math.max(Math.max(box.minX - point.x, 0.0), point.x - box.maxX);
        double dy = Math.max(Math.max(box.minY - point.y, 0.0), point.y - box.maxY);
        double dz = Math.max(Math.max(box.minZ - point.z, 0.0), point.z - box.maxZ);
        return dx * dx + dy * dy + dz * dz;
    }

    public static List<LivingEntity> getLivingEntitiesInSphere(ServerLevel level, Vec3 center, double radius) {
        return getEntitiesInSphere(level, center, radius, LivingEntity.class);
    }
}