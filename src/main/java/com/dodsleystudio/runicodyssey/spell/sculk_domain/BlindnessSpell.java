package com.dodsleystudio.runicodyssey.spell.sculk_domain;

import com.dodsleystudio.runicodyssey.entity.ModEntityTags;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class BlindnessSpell implements Spell {
    private static final int COST = 0;
    private static final int COOLDOWN = 20;
    private static final int CASTING_TIME = 30;
    private static final double RANGE = 16.0D;
    private static final int EFFECT_DURATION = 200;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Entity cast only
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        int durationTicks = calculateDuration(power);

        if (target instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, durationTicks, 0));
        } else if (target instanceof Mob mob) {
            if (!isImmuneToBlindness(mob)) {
                mob.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, durationTicks, 0));

                int wanderIntervalTicks = 20; // Frequency of new direction
                MobConfusionTracker.startConfusion(mob, durationTicks, wanderIntervalTicks);
            }
        }

        // Build corruption as a Sculk spell
        caster.getData(ModSpellAttachments.SPIRITUAL_DATA).addCorruption(power);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        if (target == null || !target.isAlive()) { return; }

        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        SoundShapeUtil.risingOverTime(level, SoundEvents.WITHER_AMBIENT, caster.position(), elapsedTicks, progress, 5);

        // End at targets eyes
        Vec3 eyes = target.getEyePosition();
        int particleCount = 1 + (int) (progress * 3.0F);

        // effect at target's eyes
        CastVisualUtil.burst(level, eyes, target, ParticleTypes.SQUID_INK, particleCount, 0.25D, 0.25D, 0.25D, 0.01D);
    }

    @Override
    public SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.TARGET_ENTITY;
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
    public double getTargetingRange(int power) {
        return RANGE;
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("duration", Unit.DURATION, this::calculateDuration));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SCULK;
    }

    private int calculateDuration(int power) {
        return EFFECT_DURATION + (100 * (power-1));
    }

    private static boolean isImmuneToBlindness(Mob mob) {
        return mob.getType().is(ModEntityTags.BLINDNESS_IMMUNE);
    }
}
