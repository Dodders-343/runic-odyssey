package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.spell.ModSpells;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellCasting;
import com.dodsleystudio.doddercraft.util.ExperienceCalcUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = "doddercraft")
public class SpellEvents {

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        ResourceLocation spellId = stack.get(ModDataComponents.SPELL.get());

        // no spell on this item, let vanilla behavior run normally
        if (spellId == null) {
            return;
        }

        // Spell detected, block usual right trigger from firing
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        // only actually cast server-side
        if (event.getLevel().isClientSide) {
            return;
        }

        Spell spell = ModSpells.get(spellId);
        if (spell == null) {
            return;
        }

        Integer override = stack.get(ModDataComponents.COST_OVERRIDE.get());
        int cost = override != null ? override : spell.getCost();

        Integer powerValue = stack.get(ModDataComponents.POWER.get());
        int power = powerValue != null ? powerValue : 1;

        boolean cast = SpellCasting.tryCast(spell, (ServerLevel) event.getLevel(), event.getEntity(), cost, power);

        if (cast && Boolean.TRUE.equals(stack.get(ModDataComponents.CONSUME_ON_CAST.get()))) {
            player.getItemInHand(event.getHand()).shrink(1);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) {
            return; // only trigger when sneaking
        }

        ItemStack stack = event.getItemStack();
        ResourceLocation spellId = stack.get(ModDataComponents.SPELL.get());
        if (spellId == null) return;

        // Cancel before server-side check to ensure right click cancellation
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getLevel().isClientSide) return;

        Spell spell = ModSpells.get(spellId);
        if (spell == null || !(event.getTarget() instanceof LivingEntity target)) return;

        Integer powerValue = stack.get(ModDataComponents.POWER.get());
        int power = powerValue != null ? powerValue : 1;

        Integer override = stack.get(ModDataComponents.COST_OVERRIDE.get());
        int cost = override != null ? override : spell.getCost();

        if (ExperienceCalcUtil.getPlayerTotalXp(player) < cost) {
            player.displayClientMessage(Component.literal("Not enough experience!"), true);
            return;
        }

        ServerLevel level = (ServerLevel) event.getLevel();

        spell.castOnEntity(level, player, target, power);
        player.giveExperiencePoints(-cost);

        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                spell.getDomain().getCastSound(), SoundSource.PLAYERS, 1.0F, 1.0F);

        if (Boolean.TRUE.equals(stack.get(ModDataComponents.CONSUME_ON_CAST.get()))) {
            player.getItemInHand(event.getHand()).shrink(1);
        }
    }
}