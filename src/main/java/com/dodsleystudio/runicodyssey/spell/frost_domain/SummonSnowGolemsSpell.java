package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.spell.common.summon.SummonUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.core.SpellTarget;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SummonSnowGolemsSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 800;
    private static final int CASTING_TIME = 10;
    private static final double RANGE = 24.0D;

    private static final int GOLEM_COUNT = 3;
    private static final int BASE_DURATION = 600;
    private static final int DURATION_PER_POWER = 200;
    private static final float BASE_HEALTH = 4.0F; // A vanilla snow golem
    private static final float HEALTH_PER_POWER = 1.0F;
    private static final float DAMAGE_PER_POWER = 0.5F; // Power 1 is a plain snowball
    private static final int BASE_FREEZE_TICKS = 20;
    private static final int FREEZE_TICKS_PER_POWER = 10;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Ray cast only
    }

    @Override
    public void castAtTarget(ServerLevel level, Player caster, SpellTarget target, int power) {
        if (!(caster instanceof ServerPlayer owner)) return;

        // Halfway between the caster and what they aimed at, facing it. An entity makes the golems hostile to it,
        // a block leaves them passive.
        Vec3 midpoint = owner.position().add(target.location()).scale(0.5D);
        LivingEntity hostileTarget = target.entity();

        SummonUtil.summon(level, owner, ModSpellEntities.SUMMONED_SNOW_GOLEM.get(), GOLEM_COUNT,
                midpoint, target.location(), getDuration(power), hostileTarget, ParticleTypes.SNOWFLAKE,
                golem -> golem.configure(getHealth(power), getDamage(power), getFreezeTicks(power)));
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        FrostDomainUtil.basicFrostOnCastTick(level, caster, progress, elapsedTicks);
    }

    @Override
    public SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.TARGET_RAY;
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
    }

    @Override
    public int getCost(int power) { return COST * power; }

    @Override
    public int getCooldown(int power) { return COOLDOWN; }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME + (5 * power);
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("health", Unit.NONE, SummonSnowGolemsSpell::getHealth),
                SpellStat.of("damage", Unit.NONE, SummonSnowGolemsSpell::getDamage),
                SpellStat.of("duration", Unit.DURATION, SummonSnowGolemsSpell::getDuration));
    }

    @Override
    public SpellDomain getDomain() { return SpellDomain.FROST; }

    private static int getDuration(int power) {
        return BASE_DURATION + DURATION_PER_POWER * power;
    }

    private static float getHealth(int power) {
        return BASE_HEALTH + HEALTH_PER_POWER * (power - 1);
    }

    private static float getDamage(int power) {
        return DAMAGE_PER_POWER * (power - 1);
    }

    private static int getFreezeTicks(int power) {
        return BASE_FREEZE_TICKS + FREEZE_TICKS_PER_POWER * power;
    }
}
