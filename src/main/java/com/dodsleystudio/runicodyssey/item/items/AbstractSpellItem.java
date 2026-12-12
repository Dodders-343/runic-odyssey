package com.dodsleystudio.runicodyssey.item.items;

import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastState;
import com.dodsleystudio.runicodyssey.spell.core.SpellCasting;
import com.dodsleystudio.runicodyssey.spell.core.SpellTarget;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpells;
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

        SpellCastMode mode = player.isShiftKeyDown() ? spell.getShiftCastMode() : spell.getPrimaryCastMode();
        if (mode == null) { return InteractionResultHolder.fail(stack); }
        SpellCastState.setMode(player, mode);
        SpellCastState.setSecondary(player, player.isShiftKeyDown());

        LivingEntity target = null;
        if (mode == SpellCastMode.TARGET_ENTITY) {
            double range = SpellUtil.determineTargetingRange(spell, power);
            target = SpellUtil.findTargetEntity(player, range);

            if (target == null) {
                SpellCastState.clear(player);
                return InteractionResultHolder.fail(stack);
            }

            SpellCastState.setTarget(player, target);
        } else if (mode == SpellCastMode.TARGET_RAY) {
            SpellTarget hit = SpellUtil.findTarget(player, SpellUtil.determineTargetingRange(spell, power), spell.rayHitsEntities());

            if (hit == null) {
                SpellCastState.clear(player);
                return InteractionResultHolder.fail(stack);
            }

            SpellCastState.clearTarget(player);
            SpellCastState.setPoint(player, hit);
            target = hit.entity();
        } else {
            SpellCastState.clearTarget(player);
        }

        int castingTime = SpellUtil.determineCastingTime(stack, spell, power);
        int cost = SpellUtil.determineCost(stack, spell, power);

        SpellTarget point = mode == SpellCastMode.TARGET_RAY ? SpellCastState.getPoint(player) : null;
        if (!SpellCasting.canCast(spell, (ServerLevel) level, player, target, point, cost)) {
            SpellCastState.clear(player);
            return InteractionResultHolder.fail(stack);
        }

        if (castingTime <= 0) {
            boolean cast = castSpell(stack, spell, (ServerLevel) level, player, hand, cost, power);
            SpellCastState.clear(player);
            return cast ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Spell spell = resolveSpell(stack);
        if (spell == null) return InteractionResult.PASS;

        if (!player.isShiftKeyDown() || spell.getShiftCastMode() != SpellCastMode.TARGET_ENTITY) {
            return InteractionResult.PASS;
        }

        Level level = player.level();
        if (level.isClientSide) {
            return InteractionResult.CONSUME;
        }

        int power = SpellUtil.determinePower(stack);
        int castingTime = SpellUtil.determineCastingTime(stack, spell, power);
        int cost = SpellUtil.determineCost(stack, spell, power);

        // This path is only reachable while sneaking, so it is always the secondary variant
        SpellCastState.setSecondary(player, true);

        if (!SpellCasting.canCast(spell, (ServerLevel) level, player, target, null, cost)) {
            SpellCastState.clear(player);
            return InteractionResult.FAIL;
        }

        if (castingTime <= 0) {
            boolean cast = SpellCasting.tryCastOnEntity(spell, (ServerLevel) level, player, target, cost, power);
            if (cast) { SpellUtil.postCastEffects(stack, player, hand, spell, power); }
            SpellCastState.clear(player);
            return cast ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }

        SpellCastState.setMode(player, SpellCastMode.TARGET_ENTITY);
        SpellCastState.setTarget(player, target);
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) {
            return;
        }

        Spell spell = resolveSpell(stack);
        if (spell == null) { return; }

        int power = SpellUtil.determinePower(stack);

        SpellCastMode mode = SpellCastState.getMode(player);
        LivingEntity target = SpellCastState.getTarget(player);

        // Only targeted spells require a target.
        if (mode == SpellCastMode.TARGET_ENTITY) {
            if (target == null || !target.isAlive()) {
                player.stopUsingItem();
                SpellCastState.clear(player);
                return;
            }
        }

        if (mode == SpellCastMode.TARGET_RAY) {
            SpellTarget point = SpellCastState.getPoint(player);
            if (point == null || (point.entity() != null && !point.entity().isAlive())) {
                player.stopUsingItem();
                SpellCastState.clear(player);
                return;
            }
            target = point.entity();
        }

        spell.onCastTick((ServerLevel) level, player, target, power, remainingUseDuration);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            SpellCastState.clear(player); // released early = interrupted, nothing happens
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

        castSpell(stack, spell, (ServerLevel) level, player, hand, cost, power);

        SpellCastState.clear(player);

        return stack;
    }

    private Spell resolveSpell(ItemStack stack) {
        ResourceLocation spellId = stack.get(ModDataComponents.SPELL.get());
        return spellId != null ? ModSpells.get(spellId) : null;
    }

    private boolean castSpell(ItemStack stack, Spell spell, ServerLevel level, Player player,
                           InteractionHand hand, int cost, int power) {
        boolean cast;

        if (SpellCastState.getMode(player) == SpellCastMode.TARGET_ENTITY) {
            LivingEntity target = SpellCastState.consumeTarget(player);

            if (target == null || !target.isAlive()) {
                return false;
            }

            cast = SpellCasting.tryCastOnEntity(spell, level, player, target, cost, power);
        } else if (SpellCastState.getMode(player) == SpellCastMode.TARGET_RAY) {
            SpellTarget point = SpellCastState.consumePoint(player);

            if (point == null || (point.entity() != null && !point.entity().isAlive())) {
                return false;
            }

            cast = SpellCasting.tryCastAtTarget(spell, level, player, point, cost, power);
        } else {
            cast = SpellCasting.tryCast(spell, level, player, cost, power);
        }

        if (cast) { SpellUtil.postCastEffects(stack, player, hand, spell, power); }

        return cast;
    }
}
