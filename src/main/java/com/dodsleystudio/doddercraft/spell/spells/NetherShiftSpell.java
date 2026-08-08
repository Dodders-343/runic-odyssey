package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class NetherShiftSpell implements Spell {
    private static final int COST = 15;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        handleShift(level, player);
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        handleShift(level, target);
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        return level.dimension() != Level.END;
    }

    @Override
    public int getCost() {
        return COST;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Nether Shift");
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }

    private void handleShift(ServerLevel level,  LivingEntity target) {
        boolean inNether = level.dimension() == Level.NETHER;

        if (inNether) {
            // shifting Nether -> Overworld with no tether active: a plain one-off move
            MinecraftServer server = level.getServer();
            if (server == null) return;
            ServerLevel overworld = server.getLevel(Level.OVERWORLD);
            if (overworld == null) return;

            int x = (int) (target.getX() * 8.0); // 1 block in the nether is worth 8 in the overworld
            int z = (int) (target.getZ() * 8.0);
            BlockPos pos = TeleportHelper.findSafePos(overworld, x, z);
            TeleportHelper.teleport(level, overworld, target, pos, target.getYRot(), target.getXRot());
            return;
        }

        TeleportHelper.sendAway(level, target, Level.NETHER, ModEffects.OVERWORLD_TETHER, 1200);
    }
}
