package com.dodsleystudio.runicodyssey.spell.stone_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastState;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.OptionalDouble;
import javax.annotation.Nullable;

public class FangsSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 60;
    private static final int CASTING_TIME = 20;

    private static final float BASE_DAMAGE = 6.0F; // An Evoker's fangs
    private static final float DAMAGE_PER_POWER = 1.0F;

    private static final int BASE_LINE_FANGS = 16; // As many as an Evoker's
    private static final int LINE_FANGS_PER_POWER = 1;
    private static final double LINE_SPACING = 1.25D;

    // The circle starts as the Evoker's two rings, 5 and 8 fangs. Stronger casts add rings outside them.
    private static final int BASE_RINGS = 2;
    private static final int POWERS_PER_EXTRA_RING = 3; // A third ring at power 4 and a fourth at power 7
    private static final int INNER_FANGS = 5;
    private static final int FANGS_PER_RING = 3;
    private static final double INNER_RADIUS = 1.5D;
    private static final double RING_SPACING = 1.0D;
    private static final int RING_DELAY = 3;
    private static final float RING_OFFSET = Mth.TWO_PI / 5.0F; // So the rings don't line up

    @Override
    public void cast(ServerLevel level, Player caster, int power) {
        // Whether they were sneaking when the cast began, so letting go partway doesn't change the shape
        if (SpellCastState.isSecondary(caster)) {
            castCircle(level, caster, power);
        } else {
            castLine(level, caster, power);
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.CRIT, progress);

        // The Evoker's own warning, once as the cast begins
        if (remainingUseDuration == getCastingTime(power)) {
            level.playSound(null, handPosition.x, handPosition.y, handPosition.z,
                    SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, 0.6F, 1.0F);
        }
    }

    // Checked as the cast starts and again as it finishes. A rider counts as grounded when their mount is.
    @Override
    public Component getCastBlockedReason(Player caster, @Nullable LivingEntity target) {
        return caster.getRootVehicle().onGround()
                ? null
                : Component.translatable("message.runic_odyssey.feet_not_on_ground");
    }

    // A row the way the caster is facing, each fang rising a tick after the one before
    private static void castLine(ServerLevel level, Player caster, int power) {
        float yaw = facingYaw(caster);
        double groundY = getGroundHeight(caster);

        for (int i = 0; i < getLineFangs(power); i++) {
            double distance = LINE_SPACING * (i + 1);
            double x = caster.getX() + Mth.cos(yaw) * distance;
            double z = caster.getZ() + Mth.sin(yaw) * distance;

            // Each fang looks for the ground from the height of the last, so the line follows hills and steps
            OptionalDouble y = findGround(level, x, groundY, z);
            if (y.isEmpty()) continue;

            groundY = y.getAsDouble();
            spawnFang(level, caster, new Vec3(x, groundY, z), yaw, i, getDamage(power));
        }
    }

    // Rings around the caster, each rising just after the one inside it
    private static void castCircle(ServerLevel level, Player caster, int power) {
        float yaw = facingYaw(caster);
        for (int ring = 0; ring < getRings(power); ring++) {
            castRing(level, caster, INNER_FANGS + ring * FANGS_PER_RING, INNER_RADIUS + ring * RING_SPACING,
                    yaw + ring * RING_OFFSET, ring * RING_DELAY, getDamage(power));
        }
    }

    private static void castRing(ServerLevel level, Player caster, int count, double radius, float startYaw,
                                 int delay, float damage) {
        for (int i = 0; i < count; i++) {
            float yaw = startYaw + i * Mth.TWO_PI / count;
            double x = caster.getX() + Mth.cos(yaw) * radius;
            double z = caster.getZ() + Mth.sin(yaw) * radius;

            OptionalDouble y = findGround(level, x, getGroundHeight(caster), z);
            if (y.isPresent()) {
                spawnFang(level, caster, new Vec3(x, y.getAsDouble(), z), yaw, delay, damage);
            }
        }
    }

    // The way the caster is looking, level with the ground, in radians
    private static float facingYaw(Player caster) {
        return (float) Mth.atan2(caster.getLookAngle().z, caster.getLookAngle().x);
    }

    // Where the caster's feet would be, which for a rider is at the feet of what they're riding
    private static double getGroundHeight(Player caster) {
        return caster.getRootVehicle().getY();
    }

    // The top of the ground near the given height: up to a block above it or two below. Empty if there is none.
    private static OptionalDouble findGround(ServerLevel level, double x, double nearY, double z) {
        BlockPos pos = BlockPos.containing(x, nearY + 1.0D, z);
        int lowest = Mth.floor(nearY) - 1;

        do {
            BlockPos below = pos.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                BlockState state = level.getBlockState(pos);
                VoxelShape shape = state.getCollisionShape(level, pos);
                double height = shape.isEmpty() ? 0.0D : shape.max(Direction.Axis.Y);

                // A full block here means a wall too tall to climb
                if (height >= 1.0D) return OptionalDouble.empty();
                return OptionalDouble.of(pos.getY() + height);
            }
            pos = below;
        } while (pos.getY() >= lowest);

        return OptionalDouble.empty();
    }

    // The yaw is in radians, as the fangs take it
    private static void spawnFang(ServerLevel level, Player caster, Vec3 position, float yaw, int delay, float damage) {
        EvokerFangs fangs = new EvokerFangs(level, position.x, position.y, position.z, yaw, delay, caster);
        FangsEvents.setDamage(fangs, damage);
        level.addFreshEntity(fangs);
        level.gameEvent(GameEvent.ENTITY_PLACE, position, GameEvent.Context.of(caster));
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
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("damage", Unit.NONE, FangsSpell::getDamage),
                SpellStat.of("length", Unit.BLOCKS, FangsSpell::getLineLength),
                SpellStat.of("radius", Unit.BLOCKS, FangsSpell::getCircleRadius));
    }

    @Override
    public List<Component> getNotes(int minPower, int maxPower) {
        return List.of(Component.translatable("spell.runic_odyssey.fangs_spell.sneak"));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.STONE;
    }

    private static float getDamage(int power) {
        return BASE_DAMAGE + DAMAGE_PER_POWER * (power - 1);
    }

    private static int getLineFangs(int power) {
        return BASE_LINE_FANGS + LINE_FANGS_PER_POWER * (power - 1);
    }

    // How far out the last fang of the line comes up
    private static double getLineLength(int power) {
        return LINE_SPACING * getLineFangs(power);
    }

    private static double getCircleRadius(int power) {
        return INNER_RADIUS + RING_SPACING * (getRings(power) - 1);
    }

    private static int getRings(int power) {
        return BASE_RINGS + (power - 1) / POWERS_PER_EXTRA_RING;
    }
}
