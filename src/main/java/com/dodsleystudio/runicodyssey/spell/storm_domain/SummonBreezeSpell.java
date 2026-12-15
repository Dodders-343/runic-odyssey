package com.dodsleystudio.runicodyssey.spell.storm_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.summon.SummonUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.core.SpellTarget;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SummonBreezeSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 1200;
    private static final int CASTING_TIME = 10;
    private static final double RANGE = 24.0D;
    private static final int MAX_POWER = 8;

    private static final int BASE_DURATION = 800;
    private static final int DURATION_PER_POWER = 200;
    private static final float BASE_HEALTH = 20.0F;
    private static final float MAX_HEALTH = 40.0F; // A vanilla Breeze has 30
    private static final float BASE_DAMAGE = 1.0F; // A vanilla Breeze's wind charge
    private static final float MAX_DAMAGE = 3.0F;
    private static final float MAX_SCALE = 1.5F; // Not shown in the tooltip
    private static final int POWERS_PER_EXTRA_SHOT = 3;
    private static final int MAX_SHOTS = 3;
    // Vanilla's charge-up at powers 1 and 2, then a tick quicker per power, to about half at power 8. Not in the tooltip.
    private static final int FASTER_FROM_POWER = 3;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Ray cast only
    }

    @Override
    public void castAtTarget(ServerLevel level, Player caster, SpellTarget target, int power) {
        if (!(caster instanceof ServerPlayer owner)) return;

        Vec3 midpoint = owner.position().add(target.location()).scale(0.5D);
        LivingEntity hostileTarget = target.entity();

        SummonUtil.summon(level, owner, ModSpellEntities.SUMMONED_BREEZE.get(), 1,
                midpoint, target.location(), getDuration(power), hostileTarget,
                breeze -> breeze.configure(getHealth(power), getShots(power), getDamage(power), getChargeUp(power), getScale(power)));
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        SoundShapeUtil.risingOverTime(level, SoundEvents.BREEZE_CHARGE, caster.position(), elapsedTicks, progress, 10);
        CastVisualUtil.handCharge(level, caster, ParticleTypes.SMALL_GUST, progress);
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
                SpellStat.of("health", Unit.NONE, SummonBreezeSpell::getHealth),
                SpellStat.of("damage", Unit.NONE, SummonBreezeSpell::getDamage),
                SpellStat.of("shots", Unit.NONE, SummonBreezeSpell::getShots),
                SpellStat.of("duration", Unit.DURATION, SummonBreezeSpell::getDuration));
    }

    @Override
    public SpellDomain getDomain() { return SpellDomain.STORM; }

    private static int getDuration(int power) {
        return BASE_DURATION + DURATION_PER_POWER * power;
    }

    private static float getHealth(int power) {
        return BASE_HEALTH + (MAX_HEALTH - BASE_HEALTH) * (power - 1) / (MAX_POWER - 1);
    }

    private static float getDamage(int power) {
        return BASE_DAMAGE + (MAX_DAMAGE - BASE_DAMAGE) * (power - 1) / (MAX_POWER - 1);
    }

    private static int getChargeUp(int power) {
        if (power < FASTER_FROM_POWER) return SummonedBreeze.VANILLA_CHARGE_UP_TICKS;
        return SummonedBreeze.VANILLA_CHARGE_UP_TICKS + 1 - power;
    }

    private static float getScale(int power) {
        return 1.0F + (MAX_SCALE - 1.0F) * (power - 1) / (MAX_POWER - 1);
    }

    private static int getShots(int power) {
        return Math.min(1 + (power - 1) / POWERS_PER_EXTRA_SHOT, MAX_SHOTS);
    }
}
