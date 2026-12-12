package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.block.entity.DimensionDoorBlockEntity.Kind;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastState;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.core.SpellTarget;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Opens a doorway against the wall you are looking at. Each cast makes an away doorway; sneaking makes a home one.
 * You keep three at most, and {@link DimensionDoorData} says which links to which and which a new cast replaces.
 */
public class DimensionDoorSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 20;
    private static final int CASTING_TIME = 20;
    private static final double TARGETING_RANGE = 8.0D;

    // How far apart two doorways can be: this at power 1, doubling each power, with no limit at the top power
    private static final int MAX_POWER = 8;
    private static final double BASE_LINK_RANGE = 50.0D;

    // Aiming at a wall above the floor still stands the doorway on the floor, if it is no more than this far down
    private static final int MAX_SETTLE = 3;

    private static final DustParticleOptions CHARGE_DUST = new DustParticleOptions(new Vector3f(0.6F, 0.25F, 0.95F), 1.0F);

    private record Placement(BlockPos lowerPos, Direction facing) {}

    // Either a place to put the doorway, or why there isn't one
    private record PlacementResult(@Nullable Placement placement, @Nullable Component problem) {}

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Only ever cast at a point on a wall, which is castAtTarget
    }

    @Override
    public void castAtTarget(ServerLevel level, Player caster, SpellTarget target, int power) {
        Placement placement = findPlacement(level, target).placement();
        if (placement == null) return; // checked just before casting, so only if the world changed in between

        Kind kind = SpellCastState.isSecondary(caster) ? Kind.HOME : Kind.AWAY;
        DimensionDoorUtil.Outcome outcome = DimensionDoorUtil.place(level, placement.lowerPos(), placement.facing(),
                caster.getUUID(), kind, (a, b) -> canReach(a, b, power));
        caster.displayClientMessage(Component.translatable(outcome.messageKey()), true);

        BlockPos pos = placement.lowerPos();
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 60, 0.3D, 0.8D, 0.3D, 0.05D);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, CHARGE_DUST, progress);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.PORTAL_AMBIENT, handPosition, elapsedTicks, progress, 10);
    }

    // Range never blocks a cast: out of reach just means a doorway links to something else, or to nothing
    @Override
    public @Nullable Component getCastBlockedReason(Player caster, @Nullable LivingEntity target, @Nullable SpellTarget point) {
        if (!(caster.level() instanceof ServerLevel level)) return null;
        return findPlacement(level, point).problem();
    }

    // === Placement ===

    private static PlacementResult findPlacement(ServerLevel level, @Nullable SpellTarget point) {
        if (point == null || point.entity() != null || point.face() == null || point.face().getAxis().isVertical()) {
            return problem("message.runic_odyssey.dimension_door_no_wall");
        }

        Direction facing = point.face();
        Vec3 hit = point.location();

        // The cell in front of the wall face that was hit
        BlockPos lower = BlockPos.containing(hit.x + facing.getStepX() * 0.01D, hit.y, hit.z + facing.getStepZ() * 0.01D);

        // Stand it on the floor even when aiming higher up the wall
        for (int i = 0; i < MAX_SETTLE && isFree(level, lower.below()) && hasWall(level, lower.below(), facing); i++) {
            lower = lower.below();
        }

        boolean fits = isFree(level, lower) && isFree(level, lower.above())
                && hasWall(level, lower, facing) && hasWall(level, lower.above(), facing);
        if (!fits) {
            return problem("message.runic_odyssey.dimension_door_no_room");
        }
        return new PlacementResult(new Placement(lower, facing), null);
    }

    private static PlacementResult problem(String key) {
        return new PlacementResult(null, Component.translatable(key));
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        if (!level.isInWorldBounds(pos)) return false;
        BlockState state = level.getBlockState(pos);
        return state.canBeReplaced();
    }

    // Whether the cell has a solid wall behind it, facing out the way the doorway would
    private static boolean hasWall(ServerLevel level, BlockPos cell, Direction facing) {
        BlockPos wall = cell.relative(facing.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
    }

    // === Power ===

    /** Whether two doorways are close enough to link: within the link range, and in the same dimension unless at the top power. */
    public static boolean canReach(GlobalPos a, GlobalPos b, int power) {
        if (power >= MAX_POWER) return true;
        if (!a.dimension().equals(b.dimension())) return false;

        double range = getLinkRange(power);
        return a.pos().distSqr(b.pos()) <= range * range;
    }

    /** How far apart two doorways can be, in blocks. Infinite at the top power. */
    public static double getLinkRange(int power) {
        if (power >= MAX_POWER) return Double.POSITIVE_INFINITY;
        return BASE_LINK_RANGE * (1 << (Math.max(power, 1) - 1));
    }

    @Override
    public SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.TARGET_RAY;
    }

    @Override
    public boolean rayHitsEntities() {
        return false;
    }

    @Override
    public double getTargetingRange(int power) {
        return TARGETING_RANGE;
    }

    @Override
    public int getCost(int power) {
        return COST;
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
    public List<SpellStat> getStats() {
        return List.of(SpellStat.of("link_range", Unit.BLOCKS, DimensionDoorSpell::getLinkRange));
    }

    @Override
    public List<Component> getNotes(int minPower, int maxPower) {
        List<Component> notes = new ArrayList<>();
        notes.add(Component.translatable("spell.runic_odyssey.dimension_door_spell.note"));
        if (maxPower >= MAX_POWER) {
            notes.add(Component.translatable("spell.runic_odyssey.dimension_door_spell.note.dimensions"));
        }
        return notes;
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }
}
