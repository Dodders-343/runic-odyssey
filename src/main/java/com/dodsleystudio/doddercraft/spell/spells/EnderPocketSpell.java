package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;

public class EnderPocketSpell implements Spell {
    private static final int COST = 5;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        serverPlayer.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> ChestMenu.threeRows(id, inv, serverPlayer.getEnderChestInventory()),
                Component.translatable("container.enderchest")
        ));
    }

    @Override
    public int getCost() {
        return COST;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Ender Pocket");
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }
}
