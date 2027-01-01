package com.dodsleystudio.runicodyssey.spell.flame_domain;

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

import java.util.List;

public class TrailblazeSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10;
    private static final int CASTING_TIME = 20;
    private static final int EFFECT_DURATION = 2400;
    private static final int MAX_AMPLIFIER = 2;
    private static final double RANGE = 16.0D;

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
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        SoundShapeUtil.risingOverTime(level, SoundEvents.BLAZE_BURN, affected.position(), elapsedTicks, progress, 10);
        CastVisualUtil.helixRising(level, affected, ParticleTypes.FLAME, progress);
    }

    @Override
    public SpellCastMode getShiftCastMode() {
        return SpellCastMode.TARGET_ENTITY;
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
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
                SpellStat.effect(ModSpellEffects.TRAILBLAZING, TrailblazeSpell::getAmplifier),
                SpellStat.of("duration", Unit.DURATION, TrailblazeSpell::getDuration),
                SpellStat.of("jet_jump_time", Unit.DURATION, TrailblazingEffect::getJetJumpTicks));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.FLAME;
    }

    private static int getDuration(int power) {
        return EFFECT_DURATION * power;
    }

    private static int getAmplifier(int power) {
        return Math.min((power - 1) / 3, MAX_AMPLIFIER);
    }

    private void applyEffects(LivingEntity target, int power) {
        // A weaker cast that doesn't take hold leaves the stronger one's Jet Jump time alone
        if (target.addEffect(new MobEffectInstance(ModSpellEffects.TRAILBLAZING, getDuration(power), getAmplifier(power)))) {
            TrailblazingEffect.setJetJumpTicks(target, power);
        }
    }
}
