package com.dodsleystudio.doddercraft.item;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.spell.*;
import com.dodsleystudio.doddercraft.spell.util.SpellUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public abstract class AbstractSpellItem extends Item {

    public AbstractSpellItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        Spell spell = resolveSpell(stack);
        if (spell == null) { return 0; }

        int power = SpellUtil.determinePower(stack);
        return SpellUtil.determineCastingTime(stack, spell, power);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Spell spell = resolveSpell(stack);
        if (spell == null) return InteractionResultHolder.pass(stack);

        if (level.isClientSide) {
            return InteractionResultHolder.consume(stack);
        }

        int power = SpellUtil.determinePower(stack);
        int castingTime = SpellUtil.determineCastingTime(stack, spell, power);
        int cost = SpellUtil.determineCost(stack, spell, power);

        if (castingTime <= 0) {
            boolean cast = SpellCasting.tryCast(spell, (ServerLevel) level, player, cost, power);
            if (cast) SpellUtil.postCastEffects(stack, player, hand, spell, power);
            return cast ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
        }

        if (!SpellCasting.canCast(spell, (ServerLevel) level, player, cost)) {
            return InteractionResultHolder.fail(stack);
        }

        SpellCastState.clearTarget(player); // this is a self-cast, no target
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;

        Spell spell = resolveSpell(stack);
        if (spell == null) return InteractionResult.PASS;

        Level level = player.level();
        if (level.isClientSide) {
            return InteractionResult.CONSUME;
        }

        int power = SpellUtil.determinePower(stack);
        int castingTime = SpellUtil.determineCastingTime(stack, spell, power);
        int cost = SpellUtil.determineCost(stack, spell, power);

        if (castingTime <= 0) {
            boolean cast = SpellCasting.tryCastOnEntity(spell, (ServerLevel) level, player, target,  cost, power);
            if (cast) SpellUtil.postCastEffects(stack, player, hand, spell, power);
            return cast ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }

        if (!SpellCasting.canCast(spell, (ServerLevel) player.level(), player, cost)) {
            return InteractionResult.FAIL;
        }

        SpellCastState.setTarget(player, target);
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            SpellCastState.clearTarget(player); // released early = interrupted, nothing happens
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) return stack;

        Spell spell = resolveSpell(stack);
        if (spell == null) return stack;

        int power = SpellUtil.determinePower(stack);
        int cost = SpellUtil.determineCost(stack, spell, power);
        InteractionHand hand = entity.getUsedItemHand();

        LivingEntity target = SpellCastState.consumeTarget(player);
        boolean cast = (target != null)
                ? SpellCasting.tryCastOnEntity(spell, (ServerLevel) level, player, target, cost, power)
                : SpellCasting.tryCast(spell, (ServerLevel) level, player, cost, power);

        if (cast) {
            SpellUtil.postCastEffects(stack, player, hand, spell, power);
        }

        return stack;
    }

    private Spell resolveSpell(ItemStack stack) {
        ResourceLocation spellId = stack.get(ModDataComponents.SPELL.get());
        return spellId != null ? ModSpells.get(spellId) : null;
    }
}
