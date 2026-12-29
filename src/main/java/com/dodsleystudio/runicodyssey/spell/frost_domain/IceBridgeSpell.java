package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class IceBridgeSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 40;
    private static final int CASTING_TIME = 10;
    private static final double BASE_RANGE = 8.0D;
    private static final double RANGE_PER_POWER = 3.0D;
    private static final int WIDE_FROM_POWER = 4;
    private static final int EXTRA_THAW_PER_POWER = 40;
    private static final int LAVA_CLEARANCE = 3;

    @Override
    public void cast(ServerLevel level, Player caster, int power) {
        BlockPos start = BlockPos.containing(caster.getX(), caster.getRootVehicle().getY() - 0.5D, caster.getZ());
        BlockPos end = findEnd(level, caster, getRange(power));
        boolean onSurface = !caster.isEyeInFluid(FluidTags.WATER);
        Plan plan = planBridge(level, start, end, onSurface);
        List<BlockPos> deck = plan.deck();
        List<IceBridgeTracker.Slice> slices = getWidth(power) > 1
                ? widen(level, deck, start, end, onSurface)
                : deck.stream().map(pos -> new IceBridgeTracker.Slice(pos, List.of())).toList();

        IceBridgeTracker.lay(level, slices, getExtraThaw(power), caster.getUUID(), plan.stoppedByLava());
    }

    private static BlockPos findEnd(ServerLevel level, Player caster, double range) {
        Vec3 eye = caster.getEyePosition();
        Vec3 farthest = eye.add(caster.getLookAngle().scale(range));
        BlockHitResult hit = level.clip(
                new ClipContext(eye, farthest, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));

        return hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : BlockPos.containing(farthest);
    }

    private record Plan(List<BlockPos> deck, boolean stoppedByLava) {}

    // Climbs or drops at most one block per column, so the bridge can always be walked both ways
    private static Plan planBridge(ServerLevel level, BlockPos start, BlockPos end, boolean onSurface) {
        List<BlockPos> deck = new ArrayList<>();
        List<BlockPos> columns = columnsBetween(start, end);
        int rise = end.getY() - start.getY();
        BlockPos previous = null;

        for (int i = 0; i < columns.size(); i++) {
            int wanted = columns.size() == 1 ? start.getY()
                    : start.getY() + Math.round(rise * (float) i / (columns.size() - 1));
            BlockPos column = columns.get(i);

            if (previous == null) {
                previous = column.atY(start.getY());
                // The bridge can leave from here even if this block can't be part of it
                if (canUse(level, previous) && !(onSurface && isSubmerged(level, previous))) {
                    deck.add(previous);
                } else if (isNearLava(level, previous)) {
                    return new Plan(deck, true);
                }
                continue;
            }

            BlockPos next = column.atY(Mth.clamp(wanted, previous.getY() - 1, previous.getY() + 1));
            while (onSurface && next.getY() <= previous.getY() && isSubmerged(level, next)) {
                next = next.above();
            }
            if (!canStep(level, previous, next)) {
                // Terrain in the way may still be a ledge to step up onto
                next = column.atY(previous.getY() + 1);
                if (!canStep(level, previous, next)) break;
            }

            if (!canUse(level, next)) return new Plan(deck, isNearLava(level, next));
            deck.add(next);
            previous = next;
        }
        return new Plan(deck, false);
    }

    // A side block never shares a column with the middle, where it could obstruct the walkway
    private static List<IceBridgeTracker.Slice> widen(ServerLevel level, List<BlockPos> deck, BlockPos start,
                                                      BlockPos end, boolean onSurface) {
        Direction across = Math.abs(end.getX() - start.getX()) >= Math.abs(end.getZ() - start.getZ())
                ? Direction.SOUTH : Direction.EAST;

        Set<BlockPos> taken = new HashSet<>();
        for (BlockPos pos : deck) {
            taken.add(pos.atY(0));
        }

        List<IceBridgeTracker.Slice> slices = new ArrayList<>();
        for (BlockPos pos : deck) {
            List<BlockPos> sides = new ArrayList<>();
            for (BlockPos side : List.of(pos.relative(across), pos.relative(across.getOpposite()))) {
                if (taken.add(side.atY(0)) && !(onSurface && isSubmerged(level, side))) {
                    sides.add(side);
                }
            }
            slices.add(new IceBridgeTracker.Slice(pos, sides));
        }
        return slices;
    }

    // Each column shares a face with the last, so diagonals leave no gaps
    private static List<BlockPos> columnsBetween(BlockPos start, BlockPos end) {
        int stepsX = Math.abs(end.getX() - start.getX());
        int stepsZ = Math.abs(end.getZ() - start.getZ());
        int signX = Integer.signum(end.getX() - start.getX());
        int signZ = Integer.signum(end.getZ() - start.getZ());

        List<BlockPos> columns = new ArrayList<>();
        columns.add(start);

        BlockPos current = start;
        int x = 0;
        int z = 0;
        while (x < stepsX || z < stepsZ) {
            // Move along whichever axis is further behind the straight line
            if (z >= stepsZ || (x < stepsX && (x + 0.5F) * stepsZ < (z + 0.5F) * stepsX)) {
                current = current.offset(signX, 0, 0);
                x++;
            } else {
                current = current.offset(0, 0, signZ);
                z++;
            }
            columns.add(current);
        }
        return columns;
    }

    // The third block of headroom over the lower position is room to jump
    private static boolean canStep(ServerLevel level, BlockPos from, BlockPos to) {
        if (!hasHeadroom(level, to, 2)) return false;
        if (to.getY() > from.getY()) return hasHeadroom(level, from, 3);
        if (to.getY() < from.getY()) return hasHeadroom(level, to, 3);
        return true;
    }

    private static boolean hasHeadroom(ServerLevel level, BlockPos deck, int height) {
        for (int up = 1; up <= height; up++) {
            BlockPos pos = deck.above(up);
            BlockState state = LoadedChunkUtil.getBlockState(level, pos);
            if (state == null || !state.getCollisionShape(level, pos).isEmpty()) return false;
        }
        return true;
    }

    static boolean canUse(ServerLevel level, BlockPos pos) {
        BlockState state = LoadedChunkUtil.getBlockState(level, pos);
        if (state == null || level.isOutsideBuildHeight(pos) || isNearLava(level, pos)) return false;
        if (isFreezable(state) || isBreakable(level, pos, state)) return true;

        // Terrain that can be stood on serves as the deck
        VoxelShape shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) return false;
        double top = shape.max(Direction.Axis.Y);
        return top >= 0.5D && top <= 1.0D;
    }

    static boolean freeze(ServerLevel level, BlockPos pos, int extraThaw, UUID casterId) {
        BlockState state = level.getBlockState(pos);
        boolean breakable = isBreakable(level, pos, state);
        if (!isFreezable(state) && !breakable) return false;

        // A creature that can't be frozen is left a gap rather than buried
        List<LivingEntity> creatures = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos));
        if (!creatures.stream().allMatch(creature -> canBeFrozen(creature, casterId))) return false;

        if (breakable) {
            level.destroyBlock(pos, true);
            state = level.getBlockState(pos);
        }

        SpellIceTracker.trackIce(level, pos, state, extraThaw);
        level.setBlockAndUpdate(pos, ModBlocks.SPELL_ICE.get().defaultBlockState());
        creatures.forEach(creature -> FrostDomainUtil.holdFrozen(creature, casterId));
        return true;
    }

    private static boolean canBeFrozen(LivingEntity creature, UUID casterId) {
        return !creature.getUUID().equals(casterId)
                && creature.getPassengers().stream().noneMatch(rider -> rider.getUUID().equals(casterId))
                && creature.canFreeze()
                && !FrostDomainUtil.isFreezeImmune(creature);
    }

    private static boolean isSubmerged(ServerLevel level, BlockPos pos) {
        BlockState above = LoadedChunkUtil.getBlockState(level, pos.above());
        return above != null && above.getFluidState().is(FluidTags.WATER);
    }

    private static boolean isFreezable(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    // Grass, flowers, torches and the like: no collision, and a piston would break them
    private static boolean isBreakable(ServerLevel level, BlockPos pos, BlockState state) {
        return !isFreezable(state) // Pistons "break" water too
                && !state.hasBlockEntity()
                && state.getPistonPushReaction() == PushReaction.DESTROY
                && state.getCollisionShape(level, pos).isEmpty()
                && (state.getFluidState().isEmpty() || state.getFluidState().is(FluidTags.WATER));
    }

    static boolean isNearLava(ServerLevel level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-LAVA_CLEARANCE, -LAVA_CLEARANCE, -LAVA_CLEARANCE),
                center.offset(LAVA_CLEARANCE, LAVA_CLEARANCE, LAVA_CLEARANCE))) {
            BlockState state = LoadedChunkUtil.getBlockState(level, pos);
            if (state != null && state.getFluidState().is(FluidTags.LAVA)) return true;
        }
        return false;
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        FrostDomainUtil.basicFrostOnCastTick(level, caster, progress, elapsedTicks);
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("length", Unit.BLOCKS, IceBridgeSpell::getRange),
                SpellStat.of("width", Unit.BLOCKS, IceBridgeSpell::getWidth));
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
    public SpellDomain getDomain() {
        return SpellDomain.FROST;
    }

    private static double getRange(int power) {
        return BASE_RANGE + RANGE_PER_POWER * (power - 1);
    }

    private static int getWidth(int power) {
        return power >= WIDE_FROM_POWER ? 3 : 1;
    }

    private static int getExtraThaw(int power) {
        return EXTRA_THAW_PER_POWER * (power - 1);
    }
}
