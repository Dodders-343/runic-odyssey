package com.dodsleystudio.runicodyssey.spell.tide_domain;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class LandsicknessEffect extends MobEffect {
    private static final int DRAIN_PER_TICK = 5;

    public LandsicknessEffect() {
        super(MobEffectCategory.HARMFUL, 0x4A5D6E);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true; // every tick, for a smooth drain/refill rather than stepped
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.isUnderWater()) {
            int newAir = entity.getAirSupply() - DRAIN_PER_TICK;
            entity.setAirSupply(newAir);

            if (newAir <= -20) {
                entity.hurt(entity.damageSources().drown(), 1.0F);
                entity.setAirSupply(-1); // resets countdown to next damage tick
            }
        }

        return true;
    }
}
