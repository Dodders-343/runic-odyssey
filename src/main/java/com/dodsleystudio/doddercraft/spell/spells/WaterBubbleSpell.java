package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.particle.ParticleShapeUtil;
import com.dodsleystudio.doddercraft.spell.ModSpellEffects;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.data.SpellCastModeEnum;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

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
        ParticleShapeUtil.helixRising(level, center, 0.75, 2.0, 3, 20, 1.5, ParticleTypes.FALLING_WATER, level.getGameTime() * 0.1D, progress);
    }

    @Override
    public SpellCastModeEnum getShiftCastMode() {
        return SpellCastModeEnum.TARGET_ENTITY;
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
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.water_bubble_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.TIDE;
    }

    private void applyEffects(LivingEntity target, int power) {
        int durationCalc = EFFECT_DURATION * power;
        int amplifier = Math.min((power-1)/3, MAX_AMPLIFIER);

        target.addEffect(new MobEffectInstance(ModSpellEffects.WATER_BUBBLE, durationCalc, amplifier));
    }
}