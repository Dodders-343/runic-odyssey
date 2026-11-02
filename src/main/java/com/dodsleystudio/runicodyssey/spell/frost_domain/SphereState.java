package com.dodsleystudio.runicodyssey.spell.frost_domain;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * State for a single active freezing sphere: where it is, how big, how long it lasts,
 * and which blocks it has frozen into spell ice (tracked so they can be restored when
 * the sphere expires).
 */
public record SphereState(
        ServerLevel level,
        Vec3 origin,
        double radius,
        int freezeIncrement,
        int endTick,
        Map<BlockPos, BlockState> frozenBlocks,
        @Nullable UUID ownerId
) {

    /**
     * Creates a new sphere starting now, lasting {@code durationTicks} from {@code currentTick}.
     */
    public static SphereState create(ServerLevel level, Vec3 origin, double radius, int freezeIncrement,
                                     int durationTicks, int currentTick, @Nullable UUID ownerId) {
        return new SphereState(
                level,
                origin,
                radius,
                freezeIncrement,
                currentTick + durationTicks,
                new HashMap<>(),
                ownerId
        );
    }

    public boolean hasExpired(int currentTick) {
        return currentTick >= endTick;
    }
}