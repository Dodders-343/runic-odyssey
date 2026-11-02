package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.spell.common.SafeSpotUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Set;

public class TeleportUtil {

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
    public static boolean sendAway(ServerLevel level, LivingEntity target, @Nullable Player actor,
                                   ResourceKey<Level> destination,
                                Holder<MobEffect> tetherEffect, int durationTicks) {
        MinecraftServer server = level.getServer();
        if (server == null) return false;

        ServerLevel destLevel = server.getLevel(destination);
        if (destLevel == null) return false;

        double scale = destination == Level.NETHER ? 0.125 : 8.0;
        int x = (int) (target.getX() * scale);
        int z = (int) (target.getZ() * scale);
        BlockPos safePos = SafeSpotUtil.findOrCarve(destLevel, target, actor, x, z);
        if (safePos == null) return false;

        target.setData(ModSpellAttachments.RETURN_LOCATION.get(),
                new ReturnLocation(level.dimension(), target.blockPosition(), target.getYRot(), target.getXRot()));

        teleport(level, destLevel, target, safePos, target.getYRot(), target.getXRot());

        target.addEffect(new MobEffectInstance(tetherEffect, durationTicks));
        return true;
    }

    /** Reads the remembered ReturnLocation, teleports back to it or the nearest safe spot, and clears the tether. */
    public static void returnHome(LivingEntity target, Holder<MobEffect> tetherEffect) {
        ReturnLocation home = target.getData(ModSpellAttachments.RETURN_LOCATION.get());
        ServerLevel awayLevel = (ServerLevel) target.level();

        MinecraftServer server = awayLevel.getServer();
        if (server == null) return;

        ServerLevel homeLevel = server.getLevel(home.dimension());
        if (homeLevel == null) return;

        // The remembered spot may have been built over or burned since, so it is checked rather than trusted
        BlockPos arrival = SafeSpotUtil.findNear(homeLevel, target, home.pos());
        if (arrival == null) {
            arrival = SafeSpotUtil.findOrCarve(homeLevel, target, null, home.pos().getX(), home.pos().getZ());
        }
        if (arrival == null) {
            if (target instanceof Player player) {
                player.displayClientMessage(Component.translatable("message.runic_odyssey.tether_no_safe_return"), true);
            }
            return;
        }

        teleport(awayLevel, homeLevel, target, arrival, home.yRot(), home.xRot());
        target.removeEffect(tetherEffect);
    }
}
