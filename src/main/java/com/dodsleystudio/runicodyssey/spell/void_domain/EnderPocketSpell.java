package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;

public class EnderPocketSpell implements Spell {
    private static final int COST = 0;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 0;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        CastVisualUtil.handBurst(level, player, ParticleTypes.REVERSE_PORTAL, 4);

        serverPlayer.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> ChestMenu.threeRows(id, inv, serverPlayer.getEnderChestInventory()),
                Component.translatable("container.enderchest")
        ));
    }

    @Override
    public int getCost(int power) {
        return COST;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }
}
