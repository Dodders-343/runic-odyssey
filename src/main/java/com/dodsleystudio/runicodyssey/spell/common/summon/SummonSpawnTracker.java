package com.dodsleystudio.runicodyssey.spell.common.summon;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Holds a freshly cast group of summons back for a moment before they appear. An owner has at most one group
 * waiting, so a new cast replaces it, and a group whose owner logs out, dies or leaves the level never appears.
 */
@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class SummonSpawnTracker {
    public static final int SPAWN_DELAY_TICKS = 14;

    private static final double MIN_HELIX_RADIUS = 0.5D;
    private static final double HELIX_RADIUS_PER_WIDTH = 1.1D;
    private static final double HELIX_EXTRA_HEIGHT = 0.5D;
    private static final int HELIX_POINTS_PER_BLOCK = 7;
    private static final double HELIX_TURNS = 1.5D;
    private static final double HELIX_SPIN = 0.3D;
    private static final int HELIX_STRANDS = 3;

    private record Pending(ServerLevel level, List<Mob> summons, long spawnAt, int durationTicks,
                           @Nullable LivingEntity hostileTarget, ParticleOptions theme) {}

    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    static void queue(ServerLevel level, UUID ownerId, List<Mob> summons, int durationTicks,
                      @Nullable LivingEntity hostileTarget, ParticleOptions theme) {
        PENDING.put(ownerId, new Pending(level, summons, level.getGameTime() + SPAWN_DELAY_TICKS,
                durationTicks, hostileTarget, theme));
    }

    // At each spot, a helix of the spell's particle rises to the height of the summon about to appear there
    private static void drawHelices(Pending pending) {
        long now = pending.level().getGameTime();
        float progress = Mth.clamp(1.0F - (float) (pending.spawnAt() - now) / SPAWN_DELAY_TICKS, 0.0F, 1.0F);

        for (Mob mob : pending.summons()) {
            double height = mob.getBbHeight() + HELIX_EXTRA_HEIGHT;

            ParticleShapeUtil.helixRising(pending.level(), mob.position(),
                    Math.max(MIN_HELIX_RADIUS, mob.getBbWidth() * HELIX_RADIUS_PER_WIDTH), height, HELIX_STRANDS,
                    Math.max(8, (int) (height * HELIX_POINTS_PER_BLOCK)), HELIX_TURNS, pending.theme(),
                    now * HELIX_SPIN, progress);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;

        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, Pending>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Pending> entry = it.next();
            Pending pending = entry.getValue();

            ServerPlayer owner = server.getPlayerList().getPlayer(entry.getKey());
            if (owner == null || !owner.isAlive() || owner.level() != pending.level()) {
                it.remove();
                continue;
            }

            drawHelices(pending);

            if (pending.level().getGameTime() >= pending.spawnAt()) {
                it.remove();
                LivingEntity target = pending.hostileTarget();
                boolean targetValid = target != null && target.isAlive() && target.level() == pending.level();
                SummonUtil.spawn(pending.level(), entry.getKey(), pending.summons(), pending.durationTicks(),
                        targetValid ? target : null);
            }
        }
    }
}
