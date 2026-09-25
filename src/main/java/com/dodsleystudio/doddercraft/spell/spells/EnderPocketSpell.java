package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.spell.util.SpellUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.phys.Vec3;

public class EnderPocketSpell implements Spell {
    private static final int COST = 0;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 0;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        Vec3 handPosition = SpellUtil.getHandPosition(player);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, handPosition.x, handPosition.y, handPosition.z, 4,
                0.15D, 0.25D, 0.15D, 0.01D
        );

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
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.ender_pocket_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }
}
