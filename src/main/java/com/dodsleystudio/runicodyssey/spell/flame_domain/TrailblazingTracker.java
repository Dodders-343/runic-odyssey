package com.dodsleystudio.runicodyssey.spell.flame_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.frost_domain.SpellIceTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class TrailblazingTracker {
    private static final double SPACING = 0.5D;
    private static final double MAX_STEP = 4.0D; // further than this in a tick is a teleport, not a run
    private static final double HEIGHT = 0.15D;

    // A flame lasts at least 12 ticks, so redrawing every 8 keeps a point lit for about 3 seconds
    private static final int REDRAW_INTERVAL_TICKS = 8;
    private static final int LAST_REDRAW_AGE_TICKS = 40;

    // Far enough ahead that a sprinter doesn't pass them before they're seen
    private static final double FLARE_DISTANCE = 2.5D;
    private static final double FLARE_HEIGHT = 0.4D;
    private static final int FLARES_PER_TICK = 4;

    private static final int STEAM_CHANCE = 3;
    private static final double STEAM_RISE_SPEED = 0.03D;

    private static final int SPLASH_INTERVAL_TICKS = 5;
    private static final double FOOT_SPREAD = 0.25D;
    private static final int SPLASH_PARTICLES = 8;

    private static final int ICE_MELT_DELAY_TICKS = 10;

    private record IceMelt(ServerLevel level, UUID runnerId, long dueAt) {}

    private record Point(ServerLevel level, Vec3 position, long bornAt, boolean onWater) {}

    private record LastStep(ServerLevel level, Vec3 position, long time) {}

    private static final Deque<Point> TRAIL = new ArrayDeque<>();
    private static final Map<UUID, LastStep> LAST_STEPS = new HashMap<>();
    private static final Map<GlobalPos, IceMelt> ICE_MELTS = new HashMap<>();
    private static long serverTime = 0;

    // A missed tick starts a fresh trail
    static void follow(ServerLevel level, LivingEntity entity) {
        if (!entity.onGround() || entity.isInWater()) {
            LAST_STEPS.remove(entity.getUUID());
            return;
        }

        Vec3 here = entity.position();
        LastStep last = LAST_STEPS.get(entity.getUUID());

        if (last == null || last.level() != level || serverTime - last.time() > 1
                || last.position().distanceTo(here) > MAX_STEP) {
            LAST_STEPS.put(entity.getUUID(), new LastStep(level, here, serverTime));
            return;
        }

        boolean onWater = TrailblazingEffect.isRunningOnWater(entity);
        if (onWater && entity.tickCount % SPLASH_INTERVAL_TICKS == 0) {
            splash(level, entity);
        }

        Vec3 step = here.subtract(last.position());
        int points = (int) (step.length() / SPACING);
        Vec3 reached = last.position();

        if (points > 0) {
            Vec3 stride = step.normalize().scale(SPACING);
            for (int i = 0; i < points; i++) {
                Point point = new Point(level, reached.add(0, HEIGHT, 0), serverTime, onWater);
                TRAIL.add(point);
                draw(point);
                reached = reached.add(stride);
            }
            AABB now = entity.getBoundingBox();
            TrailblazingEffect.scorch(level, entity, now.minmax(now.move(last.position().subtract(here))));
        }
        LAST_STEPS.put(entity.getUUID(), new LastStep(level, reached, serverTime));
    }

    // Packed and blue ice don't melt
    static boolean isMeltableIce(BlockState state) {
        return state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE) || state.is(ModBlocks.SPELL_ICE);
    }

    static void meltBehind(ServerLevel level, BlockPos pos, LivingEntity runner) {
        ICE_MELTS.putIfAbsent(GlobalPos.of(level.dimension(), pos),
                new IceMelt(level, runner.getUUID(), serverTime + ICE_MELT_DELAY_TICKS));
    }

    static void flareAhead(ServerLevel level, LivingEntity entity) {
        if (entity.isInWater() || entity.isFallFlying()) return;

        Vec3 forward = Vec3.directionFromRotation(0, entity.getYRot());
        Vec3 at = entity.position().add(forward.scale(FLARE_DISTANCE)).add(0, FLARE_HEIGHT, 0);
        level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, FLARES_PER_TICK, 0.6, 0.3, 0.6, 0);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        serverTime++;

        while (!TRAIL.isEmpty() && serverTime - TRAIL.peek().bornAt() > LAST_REDRAW_AGE_TICKS) {
            TRAIL.poll();
        }

        for (Point point : TRAIL) {
            long age = serverTime - point.bornAt();
            if (age > 0 && age % REDRAW_INTERVAL_TICKS == 0) {
                draw(point);
            }
        }

        LAST_STEPS.values().removeIf(last -> serverTime - last.time() > 1);
        ICE_MELTS.entrySet().removeIf(melt -> tryMelt(melt.getKey().pos(), melt.getValue()));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        TRAIL.clear();
        LAST_STEPS.clear();
        ICE_MELTS.clear();
    }

    // False while the ice isn't due, or its runner is still standing over it
    private static boolean tryMelt(BlockPos pos, IceMelt melt) {
        if (serverTime < melt.dueAt()) return false;

        Entity runner = melt.level().getEntity(melt.runnerId());
        if (runner != null && new AABB(pos).inflate(0, 1, 0).intersects(runner.getBoundingBox())) return false;

        BlockState state = LoadedChunkUtil.getBlockState(melt.level(), pos);
        if (state == null || !isMeltableIce(state)) return true;

        if (state.is(ModBlocks.SPELL_ICE)) {
            SpellIceTracker.meltNow(melt.level(), pos);
        } else if (melt.level().dimensionType().ultraWarm()) {
            melt.level().removeBlock(pos, false);
        } else {
            melt.level().setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        }
        return true;
    }

    private static void draw(Point point) {
        Vec3 at = point.position();
        point.level().sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 1, 0.1, 0.05, 0.1, 0);

        if (point.onWater() && point.level().getRandom().nextInt(STEAM_CHANCE) == 0) {
            // A count of zero sends a single particle moving in the given direction
            point.level().sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0, 0, 1, 0, STEAM_RISE_SPEED);
        }
    }

    private static void splash(ServerLevel level, LivingEntity entity) {
        boolean leftFoot = (entity.tickCount / SPLASH_INTERVAL_TICKS) % 2 == 0;
        Vec3 side = Vec3.directionFromRotation(0, entity.getYRot() + 90)
                .scale(leftFoot ? -FOOT_SPREAD : FOOT_SPREAD);
        Vec3 foot = entity.position().add(side);

        level.sendParticles(ParticleTypes.SPLASH, foot.x, foot.y, foot.z, SPLASH_PARTICLES, 0.15, 0.05, 0.15, 0.1);
        level.playSound(null, foot.x, foot.y, foot.z, SoundEvents.GENERIC_SPLASH, entity.getSoundSource(),
                0.25F, leftFoot ? 1.3F : 1.6F);
    }
}
