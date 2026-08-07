package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.util.ExperienceCalcUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public class SpellCasting {
    public static boolean tryCast(Spell spell, ServerLevel level, Player player, int cost, int power) {
        if (ExperienceCalcUtil.getPlayerTotalXp(player) < cost) {
            player.displayClientMessage(Component.literal("Not enough experience!"), true);
            return false;
        }

        player.giveExperiencePoints(-cost);
        spell.cast(level, player, power);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                spell.getDomain().getCastSound(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }
}