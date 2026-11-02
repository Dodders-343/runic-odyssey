package com.dodsleystudio.runicodyssey.spell.stone_domain;

import com.dodsleystudio.runicodyssey.spell.common.BlockLockerUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class RaisedBlockEntity extends Entity {
    private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE =
            SynchedEntityData.defineId(RaisedBlockEntity.class, EntityDataSerializers.BLOCK_STATE);

    private static final int RISE_TICKS = 15;
    private static final int HOLD_TICKS = 60;
    private static final int FALL_TICKS = 15;

    private BlockPos originalPos;
    private BlockPos targetPos;
    private double baseY;
    private int ticksInState = 0;
    private int delayTicks;
    private State state = State.RISING;

    private enum State { RISING, HELD, FALLING }

    public RaisedBlockEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public static RaisedBlockEntity create(Level level, BlockPos originalPos, BlockPos targetPos, BlockState blockState, int delayTicks) {
        RaisedBlockEntity entity = new RaisedBlockEntity(ModSpellEntities.RAISED_BLOCK.get(), level);
        entity.originalPos = originalPos;
        entity.targetPos = targetPos;
        entity.baseY = originalPos.getY();
        entity.delayTicks = delayTicks;
        entity.setPos(originalPos.getX() + 0.5, entity.baseY, originalPos.getZ() + 0.5);
        entity.entityData.set(DATA_BLOCK_STATE, blockState);

        BlockLockerUtil.lockBlock(originalPos);
        BlockLockerUtil.lockBlock(targetPos);

        return entity;
    }

    public BlockState getRenderState() {
        return entityData.get(DATA_BLOCK_STATE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BLOCK_STATE, Blocks.STONE.defaultBlockState());
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        if (originalPos == null) {
            discard();
            return;
        }

        if (delayTicks > 0) {
            delayTicks--;
            return; // hold in place, rise hasn't started yet.
        }

        ticksInState++;
        int targetY = targetPos.getY();

        switch (state) {
            case RISING -> {
                double progress = Math.min(1.0, (double) ticksInState / RISE_TICKS);
                double newY = baseY + (targetY - baseY) * progress;

                pushEntitiesAbove(newY);
                setPos(getX(), newY, getZ());

                SoundShapeUtil.risingOverTime((ServerLevel) level(), SoundEvents.GRINDSTONE_USE,
                        position(), ticksInState, (float) progress);

                if (progress >= 1.0) {
                    depositBlock();
                    state = State.HELD;
                    ticksInState = 0;
                }
            }
            case HELD -> {
                if (ticksInState >= HOLD_TICKS) {
                    removeBlock();
                    state = State.FALLING;
                    ticksInState = 0;
                }
            }
            case FALLING -> {
                double progress = Math.min(1.0, (double) ticksInState / FALL_TICKS);
                setPos(getX(), targetY + (baseY - targetY) * progress, getZ());

                SoundShapeUtil.loweringOverTime((ServerLevel) level(), SoundEvents.GRINDSTONE_USE,
                        position(), ticksInState, (float) progress);

                if (progress >= 1.0) {
                    level().setBlockAndUpdate(originalPos, getRenderState());

                    BlockLockerUtil.unlockBlock(originalPos);
                    BlockLockerUtil.unlockBlock(targetPos);

                    discard();
                }
            }
        }
    }

    private void depositBlock() {
        // BlockPos target = BlockPos.containing(getX() - 0.5, targetPos.getY(), getZ() - 0.5);

        level().setBlockAndUpdate(targetPos, getRenderState());
    }

    private void removeBlock() {
        //level().setBlockAndUpdate(BlockPos.containing(getX() - 0.5, targetPos.getY(), getZ() - 0.5), Blocks.AIR.defaultBlockState());
        level().setBlockAndUpdate(targetPos, Blocks.AIR.defaultBlockState());
    }

    private void pushEntitiesAbove(double currentY) {
        AABB pushBox = new AABB(getX() - 0.5, currentY, getZ() - 0.5, getX() + 0.5, currentY + 1.0, getZ() + 0.5);
        List<Entity> occupants = level().getEntities(this, pushBox);

        for (Entity entity : occupants) {
            entity.setPos(entity.getX(), currentY + 1.0, entity.getZ());
            entity.setDeltaMovement(entity.getDeltaMovement().x, 0, entity.getDeltaMovement().z);
            entity.fallDistance = 0;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (originalPos != null) {
            tag.put("OriginalPos", NbtUtils.writeBlockPos(originalPos));
        }

        if (targetPos != null) {
            tag.put("TargetPos", NbtUtils.writeBlockPos(targetPos));
        }

        tag.putDouble("BaseY", baseY);
        tag.putInt("TicksInState", ticksInState);
        tag.putInt("DelayTicks", delayTicks);
        tag.putInt("State", state.ordinal());
        tag.put("CarriedState", NbtUtils.writeBlockState(getRenderState()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("OriginalPos")) {
            originalPos = NbtUtils.readBlockPos(tag, "OriginalPos").orElse(null);
        }

        if (tag.contains("TargetPos")) {
            targetPos = NbtUtils.readBlockPos(tag, "TargetPos").orElse(null);
        }

        baseY = tag.getDouble("BaseY");
        ticksInState = tag.getInt("TicksInState");
        delayTicks = tag.getInt("DelayTicks");
        state = State.values()[tag.getInt("State")];

        if (tag.contains("CarriedState")) {
            BlockState carried = NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), tag.getCompound("CarriedState"));
            entityData.set(DATA_BLOCK_STATE, carried);
        }
    }
}
