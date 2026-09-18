package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.entity.ModEntityTags;
import com.dodsleystudio.doddercraft.spell.ModAttachments;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellCastModeEnum;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import com.dodsleystudio.doddercraft.spell.events.MobConfusionScheduler;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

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
                MobConfusionScheduler.startConfusion(mob, durationTicks, wanderIntervalTicks);
            }
        }

        // Build corruption as a Sculk spell
        caster.getData(ModAttachments.SPIRITUAL_DATA).addCorruption(power);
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
        level.sendParticles(ParticleTypes.SQUID_INK, eyes.x, eyes.y, eyes.z, particleCount,
                0.25D, 0.25D, 0.25D, 0.01D);
    }

    @Override
    public SpellCastModeEnum getPrimaryCastMode() {
        return SpellCastModeEnum.TARGET_ENTITY;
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
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.blindness_spell").withStyle(getDomain().getColor());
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
