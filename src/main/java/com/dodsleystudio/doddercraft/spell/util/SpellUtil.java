package com.dodsleystudio.doddercraft.spell.util;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.spell.Spell;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SpellUtil {
    public static int determinePower(ItemStack stack) {
        Integer powerValue = stack.get(ModDataComponents.POWER.get());
        return powerValue != null ? powerValue : 1;
    }

    public static int determineCost(ItemStack stack, Spell spell, int power) {
        Integer override = stack.get(ModDataComponents.COST_OVERRIDE.get());
        return override != null ? override : spell.getCost(power);
    }

    public static int determineCastingTime(ItemStack stack, Spell spell, int power) {
        Integer override = stack.get(ModDataComponents.CASTING_TIME_OVERRIDE.get());
        return override != null ? override : spell.getCastingTime(power);
    }

    public static void postCastEffects(ItemStack stack, Player player, InteractionHand hand, Spell spell, int power) {
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.CONSUME_ON_CAST.get()))) {
            player.getItemInHand(hand).shrink(1);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCooldowns().addCooldown(stack.getItem(), spell.getCooldown(power));
        }
    }
}
