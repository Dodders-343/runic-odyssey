package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.block.ModBlockTags;
import com.dodsleystudio.doddercraft.spell.util.BlockLockerUtil;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.spell.entities.RaisedBlockEntity;
import com.dodsleystudio.doddercraft.spell.util.SpellUtil;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class RaiseWallSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 10;
    private static final int HEIGHT = 3;
    private static final int STAGGER_TICKS_PER_COLUMN = 3;
    private static final int GROUND_SEARCH_RANGE = HEIGHT;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Retrieves the point of origin for wall placement
        Vec3 look = player.getLookAngle().normalize();
        Vec3 facing = new Vec3(look.x, 0, look.z).normalize();
        Vec3 originVec = player.position().add(facing.scale(3));

        if (player.isShiftKeyDown()) {
            buildWallForward(level, player, power, originVec, facing);
            return;
        }

        Vec3 right = new Vec3(-facing.z, 0, facing.x);
        buildWallSideOn(level, player, power, originVec, right);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        int particleCount = 1 + (int) (progress * 3.0F);

        Vec3 handPosition = SpellUtil.getHandPosition(caster);

        DustParticleOptions stoneDust = new DustParticleOptions(new Vector3f(0.6902F, 0.7529F, 0.7804F), 1.2F);
        level.sendParticles(stoneDust, handPosition.x, handPosition.y, handPosition.z, particleCount,
                0.15D, 0.25D, 0.15D, 0.01D
        );

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.DEEPSLATE_BREAK, handPosition, elapsedTicks, progress, 2);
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
        return Component.translatable("spell.doddercraft.raise_wall_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.STONE;
    }

    private void buildWallSideOn(ServerLevel level, Player player, int power, Vec3 origin, Vec3 right) {
        // Wall will extend n=power columns either side of the central point, perpendicular to the player's facing direction
        for (int w = -power; w <= power; w++) {
            Vec3 widthVec = origin.add(right.scale(w));
            BlockPos widthPos = BlockPos.containing(widthVec);

            BlockPos surfacePos = findGroundPos(level, widthPos, player.getBlockY());
            if (surfacePos == null) continue;

            int maxColumnHeight = determineMaxColumnHeight(level, surfacePos);
            if (maxColumnHeight == 0) continue;

            int columnDelay = (w + power) * STAGGER_TICKS_PER_COLUMN; // Staggering for style points

            raiseColumn(level, surfacePos, maxColumnHeight, columnDelay);
        }
    }

    private void buildWallForward(ServerLevel level, Player player, int power, Vec3 origin, Vec3 forward) {
        // Wall will extend n=(1 + power*2) columns straight forward in the player's facing direction
        for (int w = 0; w <= (1+power*2); w++) {
            Vec3 stepVec = origin.add(forward.scale(w));
            BlockPos stepPos = BlockPos.containing(stepVec);

            BlockPos surfacePos = findGroundPos(level, stepPos, player.getBlockY());
            if (surfacePos == null) continue;

            int maxColumnHeight = determineMaxColumnHeight(level, surfacePos);
            if (maxColumnHeight == 0) continue;

            int columnDelay = w * STAGGER_TICKS_PER_COLUMN; // Staggering for style points

            raiseColumn(level, surfacePos, maxColumnHeight, columnDelay);
        }
    }

    private boolean isBendable(BlockState state) {
        return state.is(ModBlockTags.BENDABLE_EARTH);
    }

    private boolean isObstruction(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return (!state.getCollisionShape(level, pos).isEmpty() || BlockLockerUtil.blockIsLocked(pos));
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
        // Max height will not always be possible,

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

    private void raiseColumn(ServerLevel level, BlockPos surfacePos, int maxColumnHeight, int columnDelay) {
        for (int d = 0; d < maxColumnHeight; d++) {
            BlockPos sourcePos = surfacePos.below(d);

            if (BlockLockerUtil.blockIsLocked(sourcePos)) break;

            BlockState state = level.getBlockState(sourcePos);

            if (!isBendable(state)) break;

            BlockPos targetPos = sourcePos.above(maxColumnHeight);

            level.setBlockAndUpdate(sourcePos, Blocks.AIR.defaultBlockState());

            RaisedBlockEntity entity = RaisedBlockEntity.create(level, sourcePos, targetPos,  state, columnDelay);
            level.addFreshEntity(entity);
        }
    }
}
