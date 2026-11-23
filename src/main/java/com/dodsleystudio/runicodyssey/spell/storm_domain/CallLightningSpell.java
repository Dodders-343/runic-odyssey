package com.dodsleystudio.runicodyssey.spell.storm_domain;

import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CallLightningSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 40;
    private static final int CASTING_TIME = 20;
    private static final double RANGE = 150.0D;
    private static final int RADIUS = 4;
    private static final float BASE_POWER = 5.0F;
    private static final int SPARK_INTERVAL_TICKS = 2;
    private static final int SPARK_MARGIN = 1; // blocks the sparks reach past where bolts can land
    private static final float BASE_SPARKS = 2.0F;
    private static final float SPARKS_AT_FULL_CHARGE = 8.0F;
    private static final float STORM_SPARK_MULTIPLIER = 2.0F;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Ray cast only
    }

    @Override
    public void castAtTarget(ServerLevel level, Player caster, SpellTarget target, int power) {
        BlockPos center = BlockPos.containing(target.location());
        RandomSource random = level.getRandom();

        int stormPower = getStormPower(level, power);
        int strikeCount = determineStrikeCount(stormPower);
        int strikeRadius = getStrikeRadius(stormPower);

        for (int i = 0; i < strikeCount; i++) {
            int offsetX = random.nextInt(strikeRadius * 2 + 1) - strikeRadius;
            int offsetZ = random.nextInt(strikeRadius * 2 + 1) - strikeRadius;

            BlockPos randomXZ = center.offset(offsetX, 0, offsetZ);
            BlockPos strikePos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, randomXZ);

            LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
            if (lightning != null) {
                lightning.moveTo(strikePos.getX() + 0.5, strikePos.getY(), strikePos.getZ() + 0.5);
                lightning.setDamage(getDamage(stormPower));
                level.addFreshEntity(lightning);
            }
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.ELECTRIC_SPARK, progress);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.LIGHTNING_BOLT_THUNDER, handPosition, elapsedTicks, progress);

        SpellTarget point = SpellCastState.getPoint(caster);
        if (point != null && elapsedTicks % SPARK_INTERVAL_TICKS == 0) {
            int sparkRadius = getStrikeRadius(getStormPower(level, power)) + SPARK_MARGIN;
            float sparks = (BASE_SPARKS + progress * SPARKS_AT_FULL_CHARGE) * (level.isThundering() ? STORM_SPARK_MULTIPLIER : 1.0F);

            // Lifted so most of the sphere sits above the ground
            ParticleShapeUtil.ambientSphereAt(level, point.location().add(0, sparkRadius * 0.5D, 0), sparkRadius,
                    Math.round(sparks), ParticleTypes.ELECTRIC_SPARK);
        }
    }

    @Override
    public SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.TARGET_RAY;
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        // Nether has a bedrock ceiling and the End has no sky... can't make lightning in a vacuum
        return level.dimension() == Level.OVERWORLD;
    }

    @Override
    public int getCost(int power) {
        return COST * power;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN * power;
    }

    @Override
    public int getCastingTime(int power) {
        int added = (CASTING_TIME / 4) * power;
        return CASTING_TIME + added;
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("bolts", Unit.NONE, this::determineStrikeCount),
                SpellStat.of("damage", Unit.NONE, CallLightningSpell::getDamage),
                SpellStat.fixed("reach", Unit.BLOCKS, RANGE));
    }

    @Override
    public List<Component> getNotes(int minPower, int maxPower) {
        return List.of(Component.translatable("spell.runic_odyssey.call_lightning_spell.note"));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.STORM;
    }

    private static float getDamage(int power) {
        return BASE_POWER + (power * 2);
    }

    // Increase the power of the lightning by ~50% in a thunderstorm
    private static int getStormPower(ServerLevel level, int power) {
        return level.isThundering() ? Math.round(power * 1.5f) : power;
    }

    // More bolts land closer together
    private int getStrikeRadius(int stormPower) {
        return Math.max(RADIUS - determineStrikeCount(stormPower), 1);
    }

    private int determineStrikeCount(int power) {
        return 1 + (power - 1) / 3; // power 1-3 = 1 strike, 4-6 = 2, 7-9 = 3
    }
}