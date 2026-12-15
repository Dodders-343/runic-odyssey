package com.dodsleystudio.runicodyssey.block.blocks;

import com.dodsleystudio.runicodyssey.block.ModBlockEntities;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.block.entity.DimensionDoorBlockEntity;
import com.dodsleystudio.runicodyssey.spell.void_domain.DimensionDoorUtil;
import com.dodsleystudio.runicodyssey.spell.void_domain.TeleportUtil;
import com.dodsleystudio.runicodyssey.spell.void_domain.TeleportUtil.Arrival;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * A two block tall doorway standing flush against a wall. FACING is the side it opens onto, so the wall is behind it.
 * Only the lower half has a block entity.
 */
public class DimensionDoorBlock extends BaseEntityBlock implements LiquidBlockContainer {
    public static final MapCodec<DimensionDoorBlock> CODEC = simpleCodec(DimensionDoorBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    // 2 pixels thick, against the wall behind the doorway
    private static final VoxelShape NORTH_SHAPE = Block.box(0, 0, 14, 16, 16, 16);
    private static final VoxelShape SOUTH_SHAPE = Block.box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape EAST_SHAPE = Block.box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape WEST_SHAPE = Block.box(14, 0, 0, 16, 16, 16);

    // How far the doorway's plane sits from the centre of its cell: 1 pixel in from the wall, inside its shape
    private static final double PLANE_SETBACK = 0.5D - 1.0D / 16.0D;

    // Entities come out this far in front of the centre of the doorway's cell, clear of the doorway itself
    private static final double ARRIVAL_OFFSET = 0.1D;

    public DimensionDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    /** Places both halves. The caller has already checked that the space is free. */
    public static void place(ServerLevel level, BlockPos lowerPos, Direction facing, UUID owner,
                             DimensionDoorBlockEntity.Kind kind) {
        BlockState base = ModBlocks.DIMENSION_DOOR.get().defaultBlockState().setValue(FACING, facing);

        level.setBlock(lowerPos, base.setValue(HALF, DoubleBlockHalf.LOWER), Block.UPDATE_ALL);
        level.setBlock(lowerPos.above(), base.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);

        if (level.getBlockEntity(lowerPos) instanceof DimensionDoorBlockEntity door) {
            door.setup(owner, kind);
        }
    }

    /**
     * A point on the doorway's plane, relative to its lower block: {@code along} runs 0 to 1 across the doorway
     * and {@code y} up it (0 to 2). Used for drawing it and for the particles around its edge.
     */
    public static Vec3 planePoint(Direction facing, double along, double y) {
        double x = 0.5D - facing.getStepX() * PLANE_SETBACK - facing.getStepZ() * (along - 0.5D);
        double z = 0.5D - facing.getStepZ() * PLANE_SETBACK + facing.getStepX() * (along - 0.5D);
        return new Vec3(x, y, z);
    }

    /** Where an entity comes out of the doorway whose lower half is at {@code lowerPos}, or null if it isn't there. */
    @Nullable
    public static Arrival arrivalAt(ServerLevel level, BlockPos lowerPos, Direction fromFacing) {
        BlockState state = level.getBlockState(lowerPos);
        if (!state.is(ModBlocks.DIMENSION_DOOR.get()) || state.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return null;
        }

        Direction facing = state.getValue(FACING);
        Vec3 pos = Vec3.atBottomCenterOf(lowerPos)
                .add(facing.getStepX() * ARRIVAL_OFFSET, 0.0D, facing.getStepZ() * ARRIVAL_OFFSET);

        // An entity walks into the doorway looking at the wall behind it, which is the opposite of its facing,
        // and should leave looking straight out of the doorway it arrives at
        float yawDelta = Mth.wrapDegrees(facing.toYRot() - (fromFacing.toYRot() + 180.0F));
        return new Arrival(pos, yawDelta);
    }

    // === Shape ===

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> WEST_SHAPE;
        };
    }

    // The doorway itself is drawn by the block entity renderer, which only exists on the lower half
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new DimensionDoorBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // Only the client ticks, to draw the glow around the edge
        return level.isClientSide
                ? createTickerHelper(type, ModBlockEntities.DIMENSION_DOOR.get(), DimensionDoorBlockEntity::clientTick)
                : null;
    }

    // === Behaviour ===

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) return;

        // Like a vanilla portal, standing in a doorway keeps the cooldown up so an entity that has just arrived in
        // this one doesn't go straight back
        if (entity.isOnPortalCooldown()) {
            entity.setPortalCooldown(TeleportUtil.PORTAL_COOLDOWN_TICKS);
            return;
        }

        // Anywhere in the cell isn't enough: the entity has to reach the doorway itself, as with an end portal
        VoxelShape entityShape = Shapes.create(entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ()));
        if (!Shapes.joinIsNotEmpty(entityShape, state.getShape(level, pos), BooleanOp.AND)) return;

        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
        if (level.getBlockEntity(lowerPos) instanceof DimensionDoorBlockEntity door) {
            door.useDoor(entity);
        }
    }

    // Like a vanilla door, losing either half takes the other with it, whatever removed it. It also goes when the
    // wall behind it does, so it never hangs in the air
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        boolean towardsOtherHalf = direction.getAxis() == Direction.Axis.Y
                && (half == DoubleBlockHalf.LOWER) == (direction == Direction.UP);

        if (towardsOtherHalf) {
            boolean otherHalfIntact = neighborState.is(this) && neighborState.getValue(HALF) != half;
            return otherHalfIntact ? state : Blocks.AIR.defaultBlockState();
        }

        Direction facing = state.getValue(FACING);
        boolean wallGone = direction == facing.getOpposite() && !neighborState.isFaceSturdy(level, neighborPos, facing);
        return wallGone ? Blocks.AIR.defaultBlockState() : state;
    }

    // === Breaking ===

    // The shatter sound and particles are made in onRemove so they happen however the doorway goes
    @Override
    protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        boolean removed = !state.is(newState.getBlock());
        if (removed && state.getValue(HALF) == DoubleBlockHalf.LOWER && level instanceof ServerLevel serverLevel) {
            // The block entity is still there to read here, but not once super has run
            if (level.getBlockEntity(pos) instanceof DimensionDoorBlockEntity door) {
                DimensionDoorUtil.onRemoved(serverLevel, pos, door.getOwner());
            }
            playShatter(serverLevel, pos, state);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static void playShatter(ServerLevel level, BlockPos pos, BlockState state) {
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 1.0D;
        double z = pos.getZ() + 0.5D;

        level.playSound(null, x, y, z, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), x, y, z, 40, 0.3D, 0.7D, 0.3D, 0.1D);
        level.sendParticles(ParticleTypes.PORTAL, x, y, z, 40, 0.3D, 0.7D, 0.3D, 0.3D);
    }

    // === Fluids ===
    // A doorway has no collision, so without this flowing water would wash it away like a torch

    @Override
    public FluidState getFluidState(BlockState state) {
        return Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return false;
    }
}
