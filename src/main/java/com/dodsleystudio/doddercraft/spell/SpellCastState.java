package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.spell.data.SpellCastModeEnum;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SpellCastState {
    private static final Map<UUID, LivingEntity> TARGETS = new HashMap<>();
    private static final Map<UUID, SpellCastModeEnum> MODES = new HashMap<>();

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

    public static void setMode(Player player, SpellCastModeEnum mode) {
        MODES.put(player.getUUID(), mode);
    }

    public static SpellCastModeEnum getMode(Player player) {
        return MODES.get(player.getUUID());
    }

    public static void clear(Player player) {
        TARGETS.remove(player.getUUID());
        MODES.remove(player.getUUID());
    }
}