package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class SpellCasting {
    public static boolean tryCast(Spell spell, ServerLevel level, Player player, int cost, int power) {
        if(!canCast(spell, level, player, cost)) {
            return false;
        }

        float pitch = SoundShapeUtil.randomPitch(level);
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

        // Some spells (e.g. Meditation) intentionally set cast sound to null to handle it with internal logic
        SoundEvent castSound = spell.getCastSound();
        if (castSound != null) {
            float pitch = SoundShapeUtil.randomPitch(level);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    castSound, SoundSource.PLAYERS, 0.75F, pitch);
        }

        player.giveExperienceLevels(-cost);
        spell.castOnEntity(level, player, target, power);

        return true;
    }

    public static boolean canCast(Spell spell, ServerLevel level, Player player, int cost) {
        if (!spell.canCastIn(level)) {
            player.displayClientMessage(Component.translatable("message.doddercraft.cannot_cast_in_dimension"), true);
            return false;
        }

        if (player.experienceLevel < cost) {
            player.displayClientMessage(Component.translatable("message.doddercraft.not_enough_exp"), true);
            return false;
        }

        return true;
    }
}