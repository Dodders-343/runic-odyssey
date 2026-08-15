package com.dodsleystudio.doddercraft.spell;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SpellCastState {
    private static final Map<UUID, LivingEntity> TARGETS = new HashMap<>();

    public static void setTarget(Player player, LivingEntity target) {
        TARGETS.put(player.getUUID(), target);
    }

    public static void clearTarget(Player player) {
        TARGETS.remove(player.getUUID());
    }

    public static LivingEntity consumeTarget(Player player) {
        return TARGETS.remove(player.getUUID());
    }
}