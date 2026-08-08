package com.dodsleystudio.doddercraft.spell;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface Spell {
    void cast(ServerLevel level, Player player, int power);

    default void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        // no-op by default — only spells that support targeting another entity override this
    }

    default boolean canCastIn(ServerLevel level) {
        // This is for certain spells to have restrictions
        return true;
    }

    Component getDisplayName();

    SpellDomain getDomain();

    int getCost();
}