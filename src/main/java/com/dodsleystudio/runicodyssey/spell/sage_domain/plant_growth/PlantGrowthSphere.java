package com.dodsleystudio.runicodyssey.spell.sage_domain.plant_growth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * State for a single active plant growth sphere: where it is, how big, how long it lasts and when it pulses.
 * The block positions inside it are worked out once, when it is created.
 */
public record PlantGrowthSphere(
        ServerLevel level,
        Vec3 origin,
        double radius,
        int startTick,
        int endTick,
        int pulseInterval,
        List<BlockPos> positions,
        @Nullable UUID ownerId
) {

    public boolean hasExpired(int currentTick) {
        return currentTick >= endTick;
    }

    public boolean isPulseTick(int currentTick) {
        return (currentTick - startTick) % pulseInterval == 0;
    }
}
