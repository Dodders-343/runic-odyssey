package com.dodsleystudio.runicodyssey.spell.tide_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TidalWaveSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 100;
    private static final int CASTING_TIME = 30;

    private static final double BASE_RANGE = 4.0D;
    private static final double RANGE_PER_POWER = 1.5D;

    private static final float BASE_DAMAGE = 4.0F;
    private static final float DAMAGE_PER_POWER = 2.0F;

    @Override
    public void cast(ServerLevel level, Player caster, int power) {
        TidalWaveTracker.launch(level, caster, SpellUtil.getHandPosition(caster), caster.getLookAngle(),
                getRange(power), getDamage(power));
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.FALLING_WATER, progress);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, handPosition, elapsedTicks, progress, 10);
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
                SpellStat.of("length", Unit.BLOCKS, TidalWaveSpell::getRange),
                SpellStat.of("damage", Unit.NONE, TidalWaveSpell::getDamage));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.TIDE;
    }

    private static double getRange(int power) {
        return BASE_RANGE + RANGE_PER_POWER * power;
    }

    private static float getDamage(int power) {
        return BASE_DAMAGE + DAMAGE_PER_POWER * power;
    }
}
