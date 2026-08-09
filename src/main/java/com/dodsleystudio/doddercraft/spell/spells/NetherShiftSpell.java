package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.*;
import com.dodsleystudio.doddercraft.spell.util.TeleportUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class NetherShiftSpell implements Spell {
    private static final int COST = 15;
    private static final int COOLDOWN = 200;
    private static final int CASTING_TIME = 60;
    private static final int BASE_TETHER_DURATION = 1200;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        handleShift(level, player, power);
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        handleShift(level, target, power);
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        return level.dimension() != Level.END;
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
        return Component.literal("Nether Shift").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }

    private void handleShift(ServerLevel level,  LivingEntity target, int power) {
        boolean inNether = level.dimension() == Level.NETHER;

        if (inNether) {
            // shifting Nether -> Overworld with no tether active: a plain one-off move
            MinecraftServer server = level.getServer();
            if (server == null) return;
            ServerLevel overworld = server.getLevel(Level.OVERWORLD);
            if (overworld == null) return;

            int x = (int) (target.getX() * 8.0); // 1 block in the nether is worth 8 in the overworld
            int z = (int) (target.getZ() * 8.0);
            BlockPos pos = TeleportUtil.findSafePos(overworld, x, z);
            TeleportUtil.teleport(level, overworld, target, pos, target.getYRot(), target.getXRot());
            return;
        }


        int additionalDuration = (power > 1) ? (BASE_TETHER_DURATION * (power*2)) : 0;
        TeleportUtil.sendAway(level, target, Level.NETHER, ModEffects.OVERWORLD_TETHER, BASE_TETHER_DURATION + additionalDuration);
    }
}
