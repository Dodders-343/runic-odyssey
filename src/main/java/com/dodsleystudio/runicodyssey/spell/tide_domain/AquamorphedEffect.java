package com.dodsleystudio.runicodyssey.spell.tide_domain;

import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class AquamorphedEffect extends MobEffect {
    private static final int REGEN_PER_TICK = 7;

    public AquamorphedEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x1E90FF);
    }

    // The top tier adapts the caster fully, so only the lower ones suffocate them out of water
    static boolean causesLandsickness(int amplifier) {
        return amplifier < 2;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true; // every tick, for a smooth drain/refill rather than stepped
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();

        if (entity.isUnderWater()) {
            // Acts like water breathing: keep air fully topped up, vanilla drowning never triggers
            entity.setAirSupply(entity.getAirSupply() + REGEN_PER_TICK);

            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, amplifier, true, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, amplifier, true, false, false));

        } else if (level.isRainingAt(entity.blockPosition())) {
            entity.setAirSupply(entity.getAirSupply() + (REGEN_PER_TICK - 1));

            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, amplifier, true, false, false));
        } else {
            entity.removeEffect(MobEffects.NIGHT_VISION);
        }

        if (causesLandsickness(amplifier)) {
            entity.addEffect(new MobEffectInstance(ModSpellEffects.LANDSICKNESS,60, 0, true, true, true));
        }

        return true;
    }
}
