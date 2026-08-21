package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.block.ModBlockTags;
import com.dodsleystudio.doddercraft.entity.util.BlockLocker;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import com.dodsleystudio.doddercraft.entity.entities.RaisedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class RaiseWallSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 0; // Instant
    private static final int HEIGHT = 3;
    private static final int STAGGER_TICKS_PER_COLUMN = 3;
    private static final int GROUND_SEARCH_RANGE = HEIGHT;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Retrieves the point of origin for wall placement
        Direction facing = player.getDirection();
        Direction right = facing.getClockWise();
        BlockPos center = player.blockPosition().relative(facing, 3);

        // Wall will extend n=power columns either side of the central point
        for (int w = -power; w <= power; w++) {
            int columnDelay = (w + power) * STAGGER_TICKS_PER_COLUMN; // For style points

            BlockPos widthPos = center.relative(right, w);
            BlockPos surfacePos = findGroundPos(level, widthPos, player.getBlockY());

            if (surfacePos == null) continue;

            // Max height will not always be possible,
            int maxColumnHeight = determineMaxColumnHeight(level, surfacePos);
            if (maxColumnHeight == 0) continue;

            // Raise the column
            for (int d = 0; d < maxColumnHeight; d++) {
                BlockPos sourcePos = surfacePos.below(d);

                if (BlockLocker.blockIsLocked(sourcePos)) break;

                BlockState state = level.getBlockState(sourcePos);

                if (!isBendable(state)) break;

                BlockPos targetPos = sourcePos.above(maxColumnHeight);

                level.setBlockAndUpdate(sourcePos, Blocks.AIR.defaultBlockState());

                RaisedBlockEntity entity = RaisedBlockEntity.create(level, sourcePos, targetPos,  state, columnDelay);
                level.addFreshEntity(entity);
            }

            if (maxColumnHeight > 0) {
                RandomSource random = level.getRandom();
                float pitch = 0.7F + random.nextFloat() * 0.25F;
                level.playSound(null, widthPos.getX(), widthPos.getY(), widthPos.getZ(),
                        SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, 1.0F, pitch);
            }
        }
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        // do nothing... for now.
    }

    @Override
    public int getCost(int power) {
        return COST * power;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Raise Wall").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.STONE;
    }

    private boolean isBendable(BlockState state) {
        return state.is(ModBlockTags.BENDABLE_EARTH);
    }

    private boolean isObstruction(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return (!state.getCollisionShape(level, pos).isEmpty() || BlockLocker.blockIsLocked(pos));
    }

    private boolean isSurfaceBendable(ServerLevel level, BlockPos pos) {
        return (isBendable(level.getBlockState(pos)) && !isObstruction(level, pos.above()));
    }

    private BlockPos findGroundPos(ServerLevel level, BlockPos columnXZ, int centerY) {
        int maxY = Math.min(level.getMaxBuildHeight() - 1, centerY + GROUND_SEARCH_RANGE);
        int minY = Math.max(level.getMinBuildHeight(), centerY - GROUND_SEARCH_RANGE);

        // Prioritise looking from the center y down
        for (int y = centerY; y >= minY; y--) {
            BlockPos pos = new BlockPos(columnXZ.getX(), y, columnXZ.getZ());
            if (isSurfaceBendable(level, pos)) {
                return pos;
            }
        }

        // now start from the block above center y and look upwards
        for (int y = centerY + 1; y <= maxY; y++) {
            BlockPos pos = new BlockPos(columnXZ.getX(), y, columnXZ.getZ());
            if (isSurfaceBendable(level, pos)) {
                return pos;
            }
        }

        return null;
    }

    private int determineMaxColumnHeight(ServerLevel level, BlockPos surfacePos) {
        // Returns how tall the column can be, and how many blocks underground can become the column

        int maxColumnHeight = 0;

        for (int h = 1; h <= HEIGHT; h++) {
            // Obstructions above lower the possible column height
            BlockPos targetPos = surfacePos.above(h);
            if (isObstruction(level, targetPos)) {
                break;
            }

            // Non-bendable blocks below lower how many blocks can be risen to form the column
            BlockPos sourcePos = surfacePos.below(h - 1);
            if (!isBendable(level.getBlockState(sourcePos))) {
                break;
            }

            maxColumnHeight++;
        }

        return maxColumnHeight;
    }
}
