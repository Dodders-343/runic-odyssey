package com.dodsleystudio.doddercraft.spell.util;

import com.dodsleystudio.doddercraft.spell.ModSpellAttachments;
import com.dodsleystudio.doddercraft.spell.data.ReturnLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

public class TeleportUtil {

    public static BlockPos findSafePos(ServerLevel targetLevel, int x, int z) {
        int startY = targetLevel.dimension() == Level.NETHER
                ? 120
                : targetLevel.getMaxBuildHeight() - 1;
        int minY = targetLevel.getMinBuildHeight();

        for (int y = startY; y > minY; y--) {
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.above();
            BlockPos ground = feet.below();

            BlockState feetState = targetLevel.getBlockState(feet);
            BlockState headState = targetLevel.getBlockState(head);
            BlockState groundState = targetLevel.getBlockState(ground);

            boolean feetClear = feetState.isAir() && feetState.getFluidState().isEmpty();
            boolean headClear = headState.isAir() && headState.getFluidState().isEmpty();
            boolean groundIsSolid = !groundState.isAir() && groundState.getFluidState().isEmpty();

            if (feetClear && headClear && groundIsSolid) {
                return feet;
            }
        }
        return new BlockPos(x, startY, z);
    }

    /** Particles at departure, teleport, sound + particles at arrival. */
    public static void teleport(ServerLevel originLevel, ServerLevel targetLevel,
                                LivingEntity target, BlockPos pos, float yRot, float xRot) {
        double departY = target.getY() + target.getBbHeight() / 2.0;
        originLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                target.getX(), departY, target.getZ(), 80, 0.5, 1.0, 0.5, 0.05);

        target.teleportTo(targetLevel, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                Set.of(), yRot, xRot);

        targetLevel.playSound(null, pos.getX(), pos.getY(), pos.getZ(),
                SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
        targetLevel.sendParticles(ParticleTypes.PORTAL,
                pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 80, 0.5, 1.0, 0.5, 0.05);
    }

    /** Sends target to another dimension, remembering their origin, and applies a tether effect. */
    public static void sendAway(ServerLevel level, LivingEntity target,
                                ResourceKey<Level> destination,
                                Holder<MobEffect> tetherEffect, int durationTicks) {
        MinecraftServer server = level.getServer();
        if (server == null) return;

        ServerLevel destLevel = server.getLevel(destination);
        if (destLevel == null) return;

        double scale = destination == Level.NETHER ? 0.125 : 8.0;
        int x = (int) (target.getX() * scale);
        int z = (int) (target.getZ() * scale);
        BlockPos safePos = findSafePos(destLevel, x, z);

        target.setData(ModSpellAttachments.RETURN_LOCATION.get(),
                new ReturnLocation(level.dimension(), target.blockPosition(), target.getYRot(), target.getXRot()));

        teleport(level, destLevel, target, safePos, target.getYRot(), target.getXRot());

        target.addEffect(new MobEffectInstance(tetherEffect, durationTicks));
    }

    /** Reads the remembered ReturnLocation, teleports back there, and clears the tether. */
    public static void returnHome(LivingEntity target, Holder<MobEffect> tetherEffect) {
        ReturnLocation home = target.getData(ModSpellAttachments.RETURN_LOCATION.get());
        ServerLevel awayLevel = (ServerLevel) target.level();

        MinecraftServer server = awayLevel.getServer();
        if (server == null) return;

        ServerLevel homeLevel = server.getLevel(home.dimension());
        if (homeLevel == null) return;

        teleport(awayLevel, homeLevel, target, home.pos(), home.yRot(), home.xRot());
        target.removeEffect(tetherEffect);
    }
}