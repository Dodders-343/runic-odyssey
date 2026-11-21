package com.dodsleystudio.runicodyssey.spell.sage_domain;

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

public class MinimorphSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 100;
    private static final int CASTING_TIME = 40;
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

        SoundShapeUtil.loweringOverTime(level, SoundEvents.BEACON_AMBIENT, center, elapsedTicks, progress, 15);
        CastVisualUtil.helixRising(level, affected, ParticleTypes.GLOW, progress);
    }

    // TODO: MAYBE IMPLEMENT SHIFT TARGET SIZE CHANGING LATER
//    @Override
//    public SpellCastMode getShiftCastMode() {
//        return SpellCastMode.TARGET_ENTITY;
//    }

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
                SpellStat.effect(ModSpellEffects.MINIMORPHED, MinimorphSpell::getAmplifier),
                SpellStat.of("duration", Unit.DURATION, this::calculateDuration));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SAGE;
    }

    private void applyEffects(LivingEntity target, int power) {
        int durationCalc = calculateDuration(power);
        int amplifier = getAmplifier(power);

        target.addEffect(new MobEffectInstance(ModSpellEffects.MINIMORPHED, durationCalc, amplifier, false, false, true));
    }

    private static int getAmplifier(int power) {
        return Math.min((power-1)/3, MAX_AMPLIFIER);
    }

    private int calculateDuration(int power) {
        int positionInTier = (power - 1) % 3; // 0, 1, 2, resets to 0 as power crosses into the next tier
        return EFFECT_DURATION + (positionInTier * EFFECT_DURATION);
    }
}
