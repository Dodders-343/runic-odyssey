package com.dodsleystudio.runicodyssey.spell.flame_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

public class FlameDomainUtil {
    private static final String IGNITED_BY_KEY = "runic_odyssey_ignited_by";
    private static final String IGNITED_UNTIL_KEY = "runic_odyssey_ignited_until";
    private static final int CREDIT_GRACE_TICKS = 100;

    public static void basicFlameOnCastTick(ServerLevel level, Player caster, float progress, int elapsedTicks) {
        ParticleOptions particle = progress >= 0.75F ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME;

        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, particle, progress);
        SoundShapeUtil.risingOverTime(level, SoundEvents.BLAZE_BURN, handPosition, elapsedTicks, progress);
    }

    public static boolean igniteBlock(ServerLevel level, @Nullable Player owner, BlockPos pos) {
        BlockState state = LoadedChunkUtil.getBlockState(level, pos);
        if (state == null) return false;
        if (owner != null && !level.mayInteract(owner, pos)) return false;

        if (CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), Block.UPDATE_ALL_IMMEDIATE);
            level.gameEvent(owner, GameEvent.BLOCK_CHANGE, pos);
            return true;
        }

        if (state.getBlock() instanceof TntBlock) {
            state.onCaughtFire(level, pos, null, owner);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
            return true;
        }

        return placeFire(level, owner, pos);
    }

    public static boolean isNextToFlammable(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = LoadedChunkUtil.getBlockState(level, neighborPos);

            if (neighbor != null && neighbor.isFlammable(level, neighborPos, direction.getOpposite())) {
                return true;
            }
        }
        return false;
    }

    public static void igniteEntity(LivingEntity target, @Nullable Entity owner, float seconds) {
        target.igniteForSeconds(seconds);

        if (owner != null && target.level() instanceof ServerLevel level) {
            CompoundTag data = target.getPersistentData();
            data.putUUID(IGNITED_BY_KEY, owner.getUUID());
            data.putLong(IGNITED_UNTIL_KEY, level.getGameTime() + Mth.ceil(seconds * 20) + CREDIT_GRACE_TICKS);
        }
    }

    @Nullable
    public static Player getIgnitionOwner(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return null;

        CompoundTag data = entity.getPersistentData();
        if (!data.hasUUID(IGNITED_BY_KEY)) return null;

        if (level.getGameTime() > data.getLong(IGNITED_UNTIL_KEY)) {
            data.remove(IGNITED_BY_KEY);
            data.remove(IGNITED_UNTIL_KEY);
            return null;
        }
        return level.getPlayerByUUID(data.getUUID(IGNITED_BY_KEY));
    }

    // Naming the owner as the attacker is what makes kills drop XP and loot for them, as with any player damage.
    public static DamageSource fireDamageSource(LivingEntity target, @Nullable Entity owner) {
        DamageSource fire = target.damageSources().inFire();
        return owner != null ? new DamageSource(fire.typeHolder(), null, owner) : fire;
    }

    private static boolean placeFire(ServerLevel level, @Nullable Player owner, BlockPos pos) {
        Direction facing = owner != null ? owner.getDirection() : Direction.NORTH;
        if (!BaseFireBlock.canBePlacedAt(level, pos, facing)) return false;

        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        level.setBlock(pos, BaseFireBlock.getState(level, pos), Block.UPDATE_ALL_IMMEDIATE);

        if (owner != null) {
            BlockState below = LoadedChunkUtil.getBlockState(level, pos.below());
            BlockEvent.EntityPlaceEvent placeEvent = new BlockEvent.EntityPlaceEvent(
                    snapshot, below != null ? below : Blocks.AIR.defaultBlockState(), owner);

            if (NeoForge.EVENT_BUS.post(placeEvent).isCanceled()) {
                snapshot.restore();
                return false;
            }
        }
        return true;
    }
}
