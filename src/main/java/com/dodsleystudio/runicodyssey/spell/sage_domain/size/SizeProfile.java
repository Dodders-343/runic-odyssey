package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public record SizeProfile(
        double scale,
        double speed,
        double reach,
        double knockback,       // Megamorph: added to attack knockback. Minimorph: scales knockback dealt, -0.5 halves it
        double attackDamage,
        float pitch,
        float volume,
        int miningRadius,
        float outerBreakChance, // each block on the mining cube's outer shell breaks with this chance, if it touches the crater
        double visibility,
        boolean quietSteps,
        double gravity,
        double jump,
        double fallDamage,
        double stepBonus,
        double hardnessPool
) {

    private static final SizeProfile[] MEGAMORPH = {
            new SizeProfile(1.0, 0.2, 1.0, 1.0, 0.2, 0.85f, 1.2f, 0, 0.0f, 1.5, false, 0.2, 0.0, 0.0, 0.6, 50.0),
            new SizeProfile(3.0, 0.5, 2.0, 2.0, 0.3, 0.7f,  1.5f, 1, 0.75f, 2.0, false, 0.1, 0.0, 0.0, 1.6, 150.0),
            new SizeProfile(7.0, 0.75, 4.0, 3.0, 0.4, 0.55f, 2.0f, 2, 0.5f, 4.0, false, 0.0, 0.0, 0.0, 2.6, 300.0)
    };

    private static final SizeProfile[] MINIMORPH = {
            new SizeProfile(-0.5, 0.0, -0.1, -0.1, -0.25, 1.15f, 0.8f, 0, 0.0f, 0.75, false, -0.1, 0.1, -0.5, 0.0, 0.0), // half size
            new SizeProfile(-0.75, 0.0, -0.3, -0.3, -0.5, 1.35f, 0.6f, 0, 0.0f, 0.5,  true,  -0.2, 0.2, -0.75, 0.0, 0.0), // quarter size
            new SizeProfile(-0.875, 0.0, -0.5, -0.5, -0.75, 1.6f,  0.4f, 0, 0.0f, 0.25, true,  -0.3, 0.3, -1.0, 0.0, 0.0), // ~eighth size
    };

    public static boolean isMegamorphed(MobEffectInstance effect) {
        return effect != null && effect.getEffect().is(ModSpellEffects.MEGAMORPHED.getKey());
    }

    public static boolean isMinimorphed(MobEffectInstance effect) {
        return effect != null && effect.getEffect().is(ModSpellEffects.MINIMORPHED.getKey());
    }

    public static SizeProfile of(MobEffectInstance effect) {
        if (isMegamorphed(effect)) return tier(MEGAMORPH, effect.getAmplifier());
        if (isMinimorphed(effect)) return tier(MINIMORPH, effect.getAmplifier());
        return null;
    }

    public static SizeProfile of(LivingEntity entity) {
        SizeProfile minimorphed = of(entity.getEffect(ModSpellEffects.MINIMORPHED));
        return minimorphed != null ? minimorphed : of(entity.getEffect(ModSpellEffects.MEGAMORPHED));
    }

    private static SizeProfile tier(SizeProfile[] tiers, int amplifier) {
        return tiers[Math.max(0, Math.min(amplifier, tiers.length - 1))];
    }
}
