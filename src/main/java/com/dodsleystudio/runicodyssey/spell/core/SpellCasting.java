package com.dodsleystudio.runicodyssey.spell.core;

import com.dodsleystudio.runicodyssey.spell.common.MobAggroUtil;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

public class SpellCasting {
    public static boolean tryCast(Spell spell, ServerLevel level, Player player, int cost, int power) {
        if(!canCast(spell, level, player, null, null, cost)) {
            return false;
        }

        playCastSound(spell, level, player.getX(), player.getY(), player.getZ());

        player.giveExperienceLevels(-cost);
        spell.cast(level, player, power);
        postCastConditionals(spell, level, player);

        return true;
    }

    public static boolean tryCastOnEntity(Spell spell, ServerLevel level, Player player, LivingEntity target, int cost, int power) {
        if(!canCast(spell, level, player, target, null, cost)) {
            return false;
        }

        playCastSound(spell, level, target.getX(), target.getY(), target.getZ());

        player.giveExperienceLevels(-cost);
        spell.castOnEntity(level, player, target, power);
        postCastConditionals(spell, level, player);

        return true;
    }

    public static boolean tryCastAtTarget(Spell spell, ServerLevel level, Player player, SpellTarget target, int cost, int power) {
        if (!canCast(spell, level, player, target.entity(), target, cost)) {
            return false;
        }

        playCastSound(spell, level, target.location().x, target.location().y, target.location().z);

        player.giveExperienceLevels(-cost);
        spell.castAtTarget(level, player, target, power);
        postCastConditionals(spell, level, player);

        return true;
    }

    public static boolean canCast(Spell spell, ServerLevel level, Player player, @Nullable LivingEntity target,
                                  @Nullable SpellTarget point, int cost) {
        if (!spell.canCastIn(level)) {
            player.displayClientMessage(Component.translatable("message.runic_odyssey.cannot_cast_in_dimension"), true);
            return false;
        }

        Component blockedReason = spell.getCastBlockedReason(player, target, point);
        if (blockedReason != null) {
            player.displayClientMessage(blockedReason, true);
            return false;
        }

        if (player.experienceLevel < cost) {
            player.displayClientMessage(Component.translatable("message.runic_odyssey.not_enough_exp"), true);
            return false;
        }

        return true;
    }

    private static void playCastSound(Spell spell, ServerLevel level, double x, double y, double z) {
        // Some spells (e.g. Meditation) intentionally set cast sound to null to handle it with internal logic
        SoundEvent castSound = spell.getCastSound();
        if (castSound == null) return;

        float pitch = SoundShapeUtil.randomPitch(level);
        level.playSound(null, x, y, z, castSound, SoundSource.PLAYERS, 0.75F, pitch);
    }

    private static void postCastConditionals(Spell spell, ServerLevel level, Player player) {
        if (spell.getDomain() == SpellDomain.SCULK) {
            double alertRadius = player.isShiftKeyDown() ? 8.0D : 16.0D;
            MobAggroUtil.alertNearbyIronGolems(level, player, alertRadius);
        }
    }
}