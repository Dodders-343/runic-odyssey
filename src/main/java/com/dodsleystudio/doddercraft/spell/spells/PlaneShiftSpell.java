package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Set;

public class PlaneShiftSpell implements Spell {
    private static final int COST = 15;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        MinecraftServer server = serverPlayer.getServer();
        if (server == null) {
            return;
        }

        boolean inNether = level.dimension() == Level.NETHER;
        ResourceKey<Level> targetDimension = inNether ? Level.OVERWORLD : Level.NETHER;
        ServerLevel targetLevel = server.getLevel(targetDimension);
        if (targetLevel == null) {
            return; // target dimension doesn't exist on this server
        }

        double scale = inNether ? 8.0 : 0.125; // Nether->Overworld x8, Overworld->Nether /8
        int targetX = (int) (player.getX() * scale);
        int targetZ = (int) (player.getZ() * scale);

        BlockPos safePos = findSafePos(targetLevel, targetX, targetZ);

        serverPlayer.teleportTo(targetLevel,
                safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5,
                Set.of(), player.getYRot(), player.getXRot());
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        if (target.level().dimension() == Level.NETHER) {
            return; // already there
        }

        MinecraftServer server = level.getServer();
        if (server == null) return;

        ServerLevel netherLevel = server.getLevel(Level.NETHER);
        if (netherLevel == null) return;

        int targetX = (int) (target.getX() * 0.125);
        int targetZ = (int) (target.getZ() * 0.125);
        BlockPos safePos = findSafePos(netherLevel, targetX, targetZ);

        target.teleportTo(netherLevel,
                safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5,
                Set.of(), target.getYRot(), target.getXRot());
    }

    @Override
    public int getCost() {
        return COST;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Plane Shift");
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }

    private BlockPos findSafePos(ServerLevel targetLevel, int x, int z) {
        int startY = targetLevel.dimension() == Level.NETHER
                ? 120 // below the Nether's bedrock ceiling
                : targetLevel.getMaxBuildHeight() - 1;
        int minY = targetLevel.getMinBuildHeight();

        for (int y = startY; y > minY; y--) {
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.above();

            if (targetLevel.getBlockState(feet).isAir()
                    && targetLevel.getBlockState(head).isAir()
                    && !targetLevel.getBlockState(feet.below()).isAir()) {
                return feet;
            }
        }
        return new BlockPos(x, startY, z); // fallback if nothing safe found
    }
}
