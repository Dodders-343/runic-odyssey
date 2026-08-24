package com.dodsleystudio.doddercraft.spell;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class SpellCasting {
    public static boolean tryCast(Spell spell, ServerLevel level, Player player, int cost, int power) {
        if(!canCast(spell, level, player, cost)) {
            return false;
        }

        float pitch = randomPitch(level);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                spell.getDomain().getCastSound(), SoundSource.PLAYERS, 0.75F, pitch);

        player.giveExperienceLevels(-cost);
        spell.cast(level, player, power);

        return true;
    }

    public static boolean tryCastOnEntity(Spell spell, ServerLevel level, Player player, LivingEntity target, int cost, int power) {
        if(!canCast(spell, level, player, cost)) {
            return false;
        }

        float pitch = randomPitch(level);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                spell.getDomain().getCastSound(), SoundSource.PLAYERS, 0.75F, pitch);

        player.giveExperienceLevels(-cost);
        spell.castOnEntity(level, player, target, power);

        return true;
    }

    public static boolean canCast(Spell spell, ServerLevel level, Player player, int cost) {
        if (!spell.canCastIn(level)) {
            player.displayClientMessage(Component.literal("You speak the arcane words... to no effect"), true);
            return false;
        }

        if (player.experienceLevel < cost) {
            player.displayClientMessage(Component.literal("Not enough experience!"), true);
            return false;
        }

        return true;
    }

    private static float randomPitch(ServerLevel level) {
        RandomSource random = level.getRandom();
        return 0.7F + random.nextFloat() * 0.25F;
    }
}