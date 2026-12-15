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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.function.Function;

public class TeleportUtil {

    /** How long an entity can't use another doorway after passing through one. */
    public static final int PORTAL_COOLDOWN_TICKS = 20;

    /**
     * Where an entity comes out of a doorway: the exact position, and how far its facing and velocity turn
     * (degrees of yaw, as {@code Entity#getYRot} counts them) so it leaves the way the destination faces.
     */
    public record Arrival(Vec3 pos, float yawDelta) {}

    /** Particles at departure, teleport, sound + particles at arrival. */
    public static void teleport(ServerLevel originLevel, ServerLevel targetLevel,
                                LivingEntity target, BlockPos pos, float yRot, float xRot) {
        playDeparture(originLevel, target);

        target.teleportTo(targetLevel, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                Set.of(), yRot, xRot);

        targetLevel.playSound(null, pos.getX(), pos.getY(), pos.getZ(),
                SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
        targetLevel.sendParticles(ParticleTypes.PORTAL,
                pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 80, 0.5, 1.0, 0.5, 0.05);
    }

    /**
     * Sends any entity through a doorway, keeping its facing and velocity (turned by the arrival's yaw delta).
     * <p>
     * The destination can be unloaded or in another dimension, and loading a chunk from inside an entity tick can
     * freeze the server (see {@link com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil}), so the trip is
     * queued until the tick finishes. It then loads the chunk around {@code anchor}, asks {@code resolveArrival}
     * where to come out, and does nothing if that returns null, for example because the destination doorway is
     * gone. The cooldown is applied straight away so the entity can't queue a second trip while it waits.
     * <p>
     * Players keep no momentum, because the client owns a player's velocity and a teleport resets it.
     *
     * @param resolveArrival called with the destination level once its chunk is loaded; may return null
     * @return true if a trip was queued, false if the entity can't use a doorway right now
     */
    public static boolean teleportThrough(Entity entity, ResourceKey<Level> destination, BlockPos anchor,
                                          Function<ServerLevel, Arrival> resolveArrival) {
        if (!(entity.level() instanceof ServerLevel originLevel)) return false;
        if (entity.isOnPortalCooldown() || !entity.canUsePortal(false)) return false;

        entity.setPortalCooldown(PORTAL_COOLDOWN_TICKS);
        originLevel.getServer().execute(() -> completeTraversal(entity, destination, anchor, resolveArrival));
        return true;
    }

    private static void completeTraversal(Entity entity, ResourceKey<Level> destination, BlockPos anchor,
                                          Function<ServerLevel, Arrival> resolveArrival) {
        // It may have died, been removed or moved on while the trip was queued
        if (!entity.isAlive() || entity.isRemoved() || !(entity.level() instanceof ServerLevel originLevel)) return;

        ServerLevel destLevel = originLevel.getServer().getLevel(destination);
        if (destLevel == null) return;
        if (destLevel != originLevel && !entity.canChangeDimensions(originLevel, destLevel)) return;

        destLevel.getChunk(anchor); // loads the chunk if it isn't already
        Arrival arrival = resolveArrival.apply(destLevel);
        if (arrival == null) return;

        // Rotating the velocity by minus the yaw change keeps it pointing the same way relative to the facing
        Vec3 speed = entity.getDeltaMovement().yRot((float) Math.toRadians(-arrival.yawDelta()));
        float yRot = entity.getYRot() + arrival.yawDelta();

        playDeparture(originLevel, entity);
        originLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        entity.changeDimension(new DimensionTransition(destLevel, arrival.pos(), speed, yRot, entity.getXRot(),
                DimensionTransition.PLACE_PORTAL_TICKET.then(arrived -> playArrival(destLevel, arrived))));
    }

    private static void playDeparture(ServerLevel level, Entity entity) {
        double departY = entity.getY() + entity.getBbHeight() / 2.0;
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                entity.getX(), departY, entity.getZ(), 80, 0.5, 1.0, 0.5, 0.05);
    }

    private static void playArrival(ServerLevel level, Entity entity) {
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.PORTAL,
                entity.getX(), entity.getY() + 1.0, entity.getZ(), 80, 0.5, 1.0, 0.5, 0.05);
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
