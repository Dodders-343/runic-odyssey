package com.dodsleystudio.doddercraft.spell;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public interface Spell {
    void cast(ServerLevel level, Player player, int power);

    Component getDisplayName();

    Component getDomain();

    int getCost();
}