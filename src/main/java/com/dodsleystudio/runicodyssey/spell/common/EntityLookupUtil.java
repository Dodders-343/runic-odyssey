package com.dodsleystudio.runicodyssey.spell.common;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.UUID;

public class EntityLookupUtil {

    /**
     * Resolves a LivingEntity by UUID by scanning all loaded server levels.
     * Returns null if the entity doesn't exist, isn't loaded, or isn't a LivingEntity.
     */
    public static LivingEntity resolveLivingEntity(UUID uuid) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;

        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof LivingEntity living) return living;
        }
        return null;
    }
}