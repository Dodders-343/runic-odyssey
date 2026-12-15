package com.dodsleystudio.runicodyssey.spell.core;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SpellCastState {
    private static final Map<UUID, LivingEntity> TARGETS = new HashMap<>();
    private static final Map<UUID, SpellCastMode> MODES = new HashMap<>();
    private static final Map<UUID, SpellTarget> POINTS = new HashMap<>();
    private static final Set<UUID> SECONDARY = new HashSet<>();

    public static LivingEntity getTarget(Player player) {
        return TARGETS.get(player.getUUID());
    }

    public static void setTarget(Player player, LivingEntity target) {
        TARGETS.put(player.getUUID(), target);
    }

    public static void clearTarget(Player player) {
        TARGETS.remove(player.getUUID());
    }

    public static LivingEntity consumeTarget(Player player) {
        return TARGETS.remove(player.getUUID());
    }

    public static SpellTarget getPoint(Player player) {
        return POINTS.get(player.getUUID());
    }

    public static void setPoint(Player player, SpellTarget point) {
        POINTS.put(player.getUUID(), point);
    }

    public static SpellTarget consumePoint(Player player) {
        return POINTS.remove(player.getUUID());
    }

    public static void setMode(Player player, SpellCastMode mode) {
        MODES.put(player.getUUID(), mode);
    }

    public static SpellCastMode getMode(Player player) {
        return MODES.get(player.getUUID());
    }

    public static void setSecondary(Player player, boolean secondary) {
        if (secondary) {
            SECONDARY.add(player.getUUID());
        } else {
            SECONDARY.remove(player.getUUID());
        }
    }

    public static boolean isSecondary(Player player) {
        return SECONDARY.contains(player.getUUID());
    }

    public static void clear(Player player) {
        TARGETS.remove(player.getUUID());
        POINTS.remove(player.getUUID());
        MODES.remove(player.getUUID());
        SECONDARY.remove(player.getUUID());
    }
}