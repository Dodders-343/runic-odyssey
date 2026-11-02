package com.dodsleystudio.runicodyssey.spell.tide_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.common.summon.SummonUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class TidalWaveTracker {
    private static final int TRAVEL_TICKS = 8;
    private static final double BEAM_RADIUS = 0.75D; // A beam 1.5 blocks wide
    private static final double KNOCKBACK = 1.5D;
    private static final float WATER_SENSITIVE_MULTIPLIER = 1.5F;
    private static final double PARTICLE_SPACING = 0.5D;
    private static final int LAVA_RADIUS_SQUARED = 4; // A radius of 2 blocks
    private static final double LAVA_SCAN_STEP = 0.25D;
    private static final int SOURCE_HOLD_TICKS = 30;
    private static final int MAX_ENTITY_SOURCES = 5;
    private static final int SOURCE_SEPARATION = 2; // Closer than this to other water and vanilla fuses them into a permanent source

    private static final class Wave {
        final ServerLevel level;
        final UUID casterId;
        final Vec3 origin;
        final Vec3 direction;
        final double length;
        final float damage;
        final BlockPos waterPos;
        final @Nullable BlockPos lavaPos;
        final Set<UUID> hit = new HashSet<>();
        int ticks;
        int entitySources;
        double travelled;

        Wave(ServerLevel level, UUID casterId, Vec3 origin, Vec3 direction, double length, float damage,
             BlockPos waterPos, @Nullable BlockPos lavaPos) {
            this.level = level;
            this.casterId = casterId;
            this.origin = origin;
            this.direction = direction;
            this.length = length;
            this.damage = damage;
            this.waterPos = waterPos;
            this.lavaPos = lavaPos;
        }
    }

    private static final class Source {
        final ServerLevel level;
        final BlockPos pos;
        int ticksLeft = SOURCE_HOLD_TICKS;

        Source(ServerLevel level, BlockPos pos) {
            this.level = level;
            this.pos = pos;
        }
    }

    private static final List<Wave> WAVES = new ArrayList<>();
    private static final List<Source> SOURCES = new ArrayList<>();

    public static void launch(ServerLevel level, Player caster, Vec3 origin, Vec3 direction, double range, float damage) {
        // The wave runs out at the first wall, so nothing past it is ever reached
        BlockHitResult clip = level.clip(new ClipContext(origin, origin.add(direction.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        double length = clip.getType() == HitResult.Type.MISS ? range : origin.distanceTo(clip.getLocation());

        // Lava counts as something the wave hits, and stops it just as a wall does
        BlockPos lavaPos = null;
        for (double d = 0.0D; d <= length; d += LAVA_SCAN_STEP) {
            BlockPos pos = BlockPos.containing(origin.add(direction.scale(d)));
            if (isLava(level, pos)) {
                lavaPos = pos;
                length = d;
                break;
            }
        }

        // The block just in front of the wall the wave hit, or at the end of its range if nothing was in the way
        BlockPos waterPos = BlockPos.containing(origin.add(direction.scale(Math.max(0.0D, length - 0.1D))));

        WAVES.add(new Wave(level, caster.getUUID(), origin, direction, length, damage, waterPos, lavaPos));
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.5F, 0.8F);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        tickSources();
        if (WAVES.isEmpty()) return;

        Iterator<Wave> it = WAVES.iterator();
        while (it.hasNext()) {
            Wave wave = it.next();
            Player caster = wave.level.getPlayerByUUID(wave.casterId);
            if (caster == null || !caster.isAlive()) {
                it.remove();
                continue;
            }

            wave.ticks++;
            double previous = wave.travelled;
            wave.travelled = wave.length * Math.min(1.0D, wave.ticks / (double) TRAVEL_TICKS);

            spawnSpray(wave, previous);
            hitEntities(wave, caster, previous);

            if (wave.ticks >= TRAVEL_TICKS) {
                it.remove();
                if (wave.lavaPos != null) {
                    solidifyLava(wave.level, caster, wave.lavaPos);
                } else {
                    placeSource(wave.level, caster, wave.waterPos);
                }
            }
        }
    }

    // Every bit of lava close to where the wave struck is cooled, flowing or not. This works in the Nether too.
    private static void solidifyLava(ServerLevel level, Player caster, BlockPos center) {
        int cooled = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx * dx + dy * dy + dz * dz > LAVA_RADIUS_SQUARED) continue;

                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!isLava(level, pos) || !level.mayInteract(caster, pos)) continue;

                    level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                            3, 0.3D, 0.2D, 0.3D, 0.02D);
                    cooled++;
                }
            }
        }

        if (cooled > 0) {
            level.playSound(null, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D,
                    SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 1.5F, 0.8F);
        }
    }

    private static boolean isLava(ServerLevel level, BlockPos pos) {
        BlockState state = LoadedChunkUtil.getBlockState(level, pos);
        return state != null && state.getBlock() instanceof LiquidBlock && state.getFluidState().is(FluidTags.LAVA);
    }

    // A brief source block: it spreads outward, and once it is removed the water it made drains away on its own
    private static boolean placeSource(ServerLevel level, Player caster, BlockPos pos) {
        // Water boils away in the Nether
        if (level.dimensionType().ultraWarm()) return false;
        if (!canHoldWater(level, caster, pos) || isNearOtherWater(level, pos)) return false;

        if (!level.getBlockState(pos).isAir()) {
            level.destroyBlock(pos, true, caster);
        }
        level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        SOURCES.add(new Source(level, pos));
        return true;
    }

    private static void tickSources() {
        if (SOURCES.isEmpty()) return;

        Iterator<Source> it = SOURCES.iterator();
        while (it.hasNext()) {
            Source source = it.next();
            if (--source.ticksLeft > 0) continue;

            // In an unloaded chunk it waits there, rather than the chunk being loaded to clean it up
            BlockState state = LoadedChunkUtil.getBlockState(source.level, source.pos);
            if (state == null) continue;

            it.remove();
            if (state.is(Blocks.WATER) && state.getFluidState().isSource()) {
                source.level.setBlockAndUpdate(source.pos, Blocks.AIR.defaultBlockState());
            }
        }
    }

    // Two sources a block apart turn the gap between them into a third, permanent one
    private static boolean isNearOtherWater(ServerLevel level, BlockPos pos) {
        for (Source other : SOURCES) {
            if (other.level == level && other.pos.getY() == pos.getY()
                    && Math.abs(other.pos.getX() - pos.getX()) <= SOURCE_SEPARATION
                    && Math.abs(other.pos.getZ() - pos.getZ()) <= SOURCE_SEPARATION) {
                return true;
            }
        }

        for (int dx = -SOURCE_SEPARATION; dx <= SOURCE_SEPARATION; dx++) {
            for (int dz = -SOURCE_SEPARATION; dz <= SOURCE_SEPARATION; dz++) {
                if (dx == 0 && dz == 0) continue;

                BlockState neighbour = LoadedChunkUtil.getBlockState(level, pos.offset(dx, 0, dz));
                if (neighbour != null && neighbour.getFluidState().isSource()) return true;
            }
        }
        return false;
    }

    private static boolean canHoldWater(ServerLevel level, Player caster, BlockPos pos) {
        BlockState state = LoadedChunkUtil.getBlockState(level, pos);
        if (state == null || !state.getFluidState().isEmpty()) return false;
        if (!state.isAir() && !state.canBeReplaced(Fluids.WATER)) return false;
        return level.getBlockEntity(pos) == null && level.mayInteract(caster, pos);
    }

    private static void spawnSpray(Wave wave, double from) {
        for (double d = from; d <= wave.travelled; d += PARTICLE_SPACING) {
            Vec3 pos = wave.origin.add(wave.direction.scale(d));
            wave.level.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y, pos.z, 20, 0.4D, 0.3D, 0.4D, 0.2D);
            wave.level.sendParticles(ParticleTypes.GUST, pos.x, pos.y, pos.z, 1, 0.4D, 0.3D, 0.4D, 0.05D);
            wave.level.sendParticles(ParticleTypes.FALLING_WATER, pos.x, pos.y + 0.3D, pos.z, 20, 0.4D, 0.3D, 0.4D, 0.0D);
        }
    }

    private static void hitEntities(Wave wave, Player caster, double from) {
        Vec3 start = wave.origin.add(wave.direction.scale(from));
        Vec3 end = wave.origin.add(wave.direction.scale(wave.travelled));
        AABB searchBox = new AABB(start, end).inflate(BEAM_RADIUS + 1.25D);

        for (LivingEntity target : wave.level.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != caster && e.isAlive() && !e.isSpectator() && !SummonUtil.areAllies(caster, e))) {
            if (wave.hit.contains(target.getUUID())) continue;

            AABB hitBox = target.getBoundingBox().inflate(BEAM_RADIUS);
            if (!hitBox.contains(start) && hitBox.clip(start, end).isEmpty()) continue;

            wave.hit.add(target.getUUID());
            hit(wave, caster, target);
        }
    }

    private static void hit(Wave wave, Player caster, LivingEntity target) {
        wave.level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.2F, 0.9F);

        float damage = target.isSensitiveToWater() ? wave.damage * WATER_SENSITIVE_MULTIPLIER : wave.damage;
        target.hurt(wave.level.damageSources().indirectMagic(caster, caster), damage);
        target.clearFire();

        if (wave.entitySources < MAX_ENTITY_SOURCES && placeSource(wave.level, caster, target.blockPosition())) {
            wave.entitySources++;
        }

        Vec3 flat = new Vec3(wave.direction.x, 0.0D, wave.direction.z);
        if (flat.lengthSqr() > 1.0E-6D) {
            double push = KNOCKBACK * (1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            Vec3 knockback = flat.normalize().scale(push);
            target.push(knockback.x, 0.0D, knockback.z);
        }
    }
}
