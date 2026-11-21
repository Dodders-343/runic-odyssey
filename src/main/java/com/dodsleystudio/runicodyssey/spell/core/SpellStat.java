package com.dodsleystudio.runicodyssey.spell.core;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;

import java.util.function.IntToDoubleFunction;
import java.util.function.IntUnaryOperator;

// One number a spell shows in tooltips, worked out from power with the same maths the spell casts with
public record SpellStat(Component label, Unit unit, IntToDoubleFunction value) {

    public enum Unit {
        NONE,
        BLOCKS,
        AREA,      // a square's side length in blocks, shown as "9×9"
        DURATION,  // in ticks, shown in seconds or minutes
        LEVEL      // an effect level from 1, shown as a Roman numeral
    }

    public static SpellStat of(String label, Unit unit, IntToDoubleFunction value) {
        return new SpellStat(Component.translatable("spell.runic_odyssey.stat." + label), unit, value);
    }

    public static SpellStat fixed(String label, Unit unit, double value) {
        return of(label, unit, power -> value);
    }

    // The level of the effect a spell grants, labelled with the effect's own name, e.g. "Windwalking: II"
    public static SpellStat effect(Holder<MobEffect> effect, IntUnaryOperator amplifier) {
        return new SpellStat(Component.translatable(effect.value().getDescriptionId()), Unit.LEVEL,
                power -> amplifier.applyAsInt(power) + 1);
    }
}
