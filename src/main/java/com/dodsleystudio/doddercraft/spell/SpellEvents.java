package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.ModDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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
}