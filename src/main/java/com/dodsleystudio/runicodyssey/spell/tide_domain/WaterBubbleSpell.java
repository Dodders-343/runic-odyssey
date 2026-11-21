package com.dodsleystudio.runicodyssey.spell.tide_domain;

import com.dodsleystudio.runicodyssey.spell.common.BubbleTracker;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class WaterBubbleSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10;
    private static final int CASTING_TIME = 20;
    private static final int EFFECT_DURATION = 2400;
    private static final int MAX_AMPLIFIER = 2;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        applyEffects(player, power);
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        applyEffects(target, power);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        LivingEntity affected = target != null ? target : caster;

        float progress = getCastingProgress(power, remainingUseDuration);
        Vec3 center = affected.position();
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        SoundShapeUtil.risingOverTime(level, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, center, elapsedTicks, progress, 10);
        CastVisualUtil.helixRising(level, affected, ParticleTypes.FALLING_WATER, progress);
    }

    @Override
    public SpellCastMode getShiftCastMode() {
        return SpellCastMode.TARGET_ENTITY;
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
                SpellStat.of("radius", Unit.BLOCKS, power -> BubbleTracker.getRadius(getAmplifier(power))),
                SpellStat.of("duration", Unit.DURATION, WaterBubbleSpell::getDuration));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.TIDE;
    }

    private static int getDuration(int power) {
        return EFFECT_DURATION * power;
    }

    private static int getAmplifier(int power) {
        return Math.min((power-1)/3, MAX_AMPLIFIER);
    }

    private void applyEffects(LivingEntity target, int power) {
        int durationCalc = getDuration(power);
        int amplifier = getAmplifier(power);

        target.addEffect(new MobEffectInstance(ModSpellEffects.WATER_BUBBLE, durationCalc, amplifier));
    }
}