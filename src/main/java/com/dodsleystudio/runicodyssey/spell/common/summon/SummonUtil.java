package com.dodsleystudio.runicodyssey.spell.common.summon;

import com.dodsleystudio.runicodyssey.spell.common.SafeSpotUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public final class SummonUtil {
    private static final double SPAWN_SPACING = 1.2D;

    private SummonUtil() {}

    // Summoning anything dismisses the owner's previous summons, so a player only ever has one group at a time.
    // The group is made and placed now, but only appears after a short wait, as a helix of the theme particle (and
    // portal particles) rises at each spot. A new cast replaces a group still waiting.
    public static <T extends Mob> void summon(ServerLevel level, ServerPlayer owner, EntityType<T> type, int count,
                                              Vec3 center, Vec3 faceToward, int durationTicks,
                                              @Nullable LivingEntity hostileTarget, ParticleOptions theme, Consumer<T> setup) {
        Vec3 forward = new Vec3(faceToward.x - center.x, 0.0D, faceToward.z - center.z);
        if (forward.lengthSqr() < 1.0E-6D) {
            forward = new Vec3(owner.getLookAngle().x, 0.0D, owner.getLookAngle().z);
        }
        forward = forward.normalize();
        Vec3 sideways = new Vec3(-forward.z, 0.0D, forward.x);
        float yaw = (float) (Mth.atan2(forward.z, forward.x) * (180.0D / Math.PI)) - 90.0F;

        List<Mob> summons = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            T mob = type.create(level);
            if (mob == null) continue;

            Vec3 wanted = center.add(sideways.scale((i - (count - 1) / 2.0D) * SPAWN_SPACING));
            BlockPos spot = SafeSpotUtil.findNear(level, mob, BlockPos.containing(wanted));
            if (spot == null) {
                mob.discard();
                continue;
            }

            mob.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, yaw, 0.0F);
            setup.accept(mob);
            summons.add(mob);
        }
        if (summons.isEmpty()) return;

        SummonSpawnTracker.queue(level, owner.getUUID(), summons, durationTicks, hostileTarget, theme);
    }

    // Brings a prepared group into the world, once its wait is over
    static void spawn(ServerLevel level, UUID ownerId, List<Mob> summons, int durationTicks,
                      @Nullable LivingEntity hostileTarget) {
        SummonTracker.dismissAll(ownerId);

        long expiresAt = level.getGameTime() + durationTicks;
        Optional<UUID> hostileId = Optional.ofNullable(hostileTarget).map(Entity::getUUID);
        for (Mob mob : summons) {
            mob.setData(ModSpellAttachments.SUMMON_DATA.get(), new SummonData(ownerId, expiresAt, hostileId));
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            mob.setPersistenceRequired();

            level.addFreshEntity(mob);
            level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0D, mob.getZ(),
                    12, 0.3D, 0.3D, 0.3D, 0.02D);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0D, mob.getZ(),
                    6, 0.3D, 0.3D, 0.3D, 0.02D);

            if (hostileTarget != null) {
                mob.setTarget(hostileTarget);
            }
        }
    }

    public static Optional<SummonData> getData(Entity entity) {
        return entity.getExistingData(ModSpellAttachments.SUMMON_DATA.get());
    }

    public static boolean isSummon(Entity entity) {
        return getData(entity).isPresent();
    }

    public static @Nullable ServerPlayer getOwner(Entity summon) {
        if (!(summon.level() instanceof ServerLevel level)) return null;

        return getData(summon)
                .map(data -> level.getServer().getPlayerList().getPlayer(data.ownerId()))
                .orElse(null);
    }

    // A summon's side is its owner; a player's side is themselves. Entities on the same side never harm each other.
    public static @Nullable UUID sideOf(Entity entity) {
        Optional<SummonData> data = getData(entity);
        if (data.isPresent()) return data.get().ownerId();
        return entity instanceof Player ? entity.getUUID() : null;
    }

    public static boolean areAllies(Entity a, Entity b) {
        UUID sideA = sideOf(a);
        return sideA != null && sideA.equals(sideOf(b));
    }

    static void clearHostileTarget(Entity summon) {
        getData(summon).ifPresent(data ->
                summon.setData(ModSpellAttachments.SUMMON_DATA.get(), data.withoutHostileTarget()));
    }
}
