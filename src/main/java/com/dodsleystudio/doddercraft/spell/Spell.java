package com.dodsleystudio.doddercraft.spell;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface Spell {
    void cast(ServerLevel level, Player player, int power);

    default void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        // no-op by default - only spells that support targeting another entity override this
        cast(level, caster, power);
    }

    default boolean canCastIn(ServerLevel level) {
        // no-op by default - only spells that support restrictions on casting based on dimension override this
        return true;
    }

    Component getDisplayName();

    SpellDomain getDomain();

    int getCost(int power);

    int getCooldown(int power);

    int getCastingTime(int power);
}