package com.dodsleystudio.runicodyssey.spell.core;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

// A spell's description, stats and notes, shared by rune tooltips, the recipe panel and JEI so they always agree
public final class SpellStatText {
    private static final int TICKS_PER_SECOND = 20;
    private static final int TICKS_PER_MINUTE = 1200;

    private SpellStatText() {}

    public static List<Component> lines(Spell spell, int power) {
        return lines(spell, power, power);
    }

    // Descriptions first, then a blank line and the stats, which always end the tooltip
    public static List<Component> lines(Spell spell, int minPower, int maxPower) {
        List<Component> lines = new ArrayList<>(descriptionLines(spell, minPower, maxPower));
        lines.addAll(statLines(spell, minPower, maxPower));
        return lines;
    }

    // The description, then any lines that depend on how or where it's cast
    public static List<Component> descriptionLines(Spell spell, int minPower, int maxPower) {
        List<Component> lines = new ArrayList<>();
        lines.add(spell.getDescription().copy().withStyle(ChatFormatting.GRAY));

        if (spell.getShiftCastMode() == SpellCastMode.TARGET_ENTITY && spell.getPrimaryCastMode() != SpellCastMode.TARGET_ENTITY) {
            lines.add(Component.translatable("spell.runic_odyssey.sneak_cast_target").withStyle(ChatFormatting.DARK_GRAY));
        }
        for (Component note : spell.getNotes(minPower, maxPower)) {
            lines.add(note.copy().withStyle(ChatFormatting.DARK_GRAY));
        }
        return lines;
    }

    // A blank line, then the stats. Stats show the lowest and highest value over every power in the range, since some
    // reset or step between tiers
    public static List<Component> statLines(Spell spell, int minPower, int maxPower) {
        List<SpellStat> stats = spell.getStats();
        if (stats.isEmpty()) return List.of();

        List<Component> lines = new ArrayList<>();
        lines.add(Component.empty());
        for (SpellStat stat : stats) {
            lines.add(statLine(stat, minPower, maxPower).withStyle(spell.getDomain().getColor()));
        }
        return lines;
    }

    private static MutableComponent statLine(SpellStat stat, int minPower, int maxPower) {
        // Starting from the infinities, not MAX_VALUE, so a stat that is itself infinite (like an unlimited range)
        // can still be the lowest or the highest
        double low = Double.POSITIVE_INFINITY;
        double high = Double.NEGATIVE_INFINITY;
        for (int power = minPower; power <= maxPower; power++) {
            double value = stat.value().applyAsDouble(power);
            low = Math.min(low, value);
            high = Math.max(high, value);
        }
        return Component.translatable("spell.runic_odyssey.stat", stat.label(), value(stat.unit(), low, high));
    }

    private static Component value(SpellStat.Unit unit, double low, double high) {
        if (low == high) return withUnit(unitKey(unit, low), number(unit, low));

        // One unit for the whole range when both ends share it, e.g. "3–17 blocks" rather than "3 blocks–17 blocks"
        String lowUnit = unitKey(unit, low);
        String highUnit = unitKey(unit, high);
        if (Objects.equals(lowUnit, highUnit)) {
            return withUnit(lowUnit, range(number(unit, low), number(unit, high)));
        }
        return range(withUnit(lowUnit, number(unit, low)), withUnit(highUnit, number(unit, high)));
    }

    private static Component range(Component low, Component high) {
        return Component.translatable("spell.runic_odyssey.stat.range", low, high);
    }

    private static Component withUnit(@Nullable String unitKey, Component number) {
        return unitKey == null ? number : Component.translatable(unitKey, number);
    }

    @Nullable
    private static String unitKey(SpellStat.Unit unit, double value) {
        if (Double.isInfinite(value)) return null; // "Unlimited" needs no unit
        return switch (unit) {
            case BLOCKS, AREA -> "spell.runic_odyssey.unit.blocks";
            case DURATION -> value >= TICKS_PER_MINUTE ? "spell.runic_odyssey.unit.minutes" : "spell.runic_odyssey.unit.seconds";
            case NONE, LEVEL -> null;
        };
    }

    private static Component number(SpellStat.Unit unit, double value) {
        if (Double.isInfinite(value)) return Component.translatable("spell.runic_odyssey.stat.unlimited");

        return switch (unit) {
            case AREA -> Component.literal(decimal(value) + "×" + decimal(value));
            case DURATION -> Component.literal(value >= TICKS_PER_MINUTE
                    ? decimal(value / TICKS_PER_MINUTE)
                    : decimal(value / TICKS_PER_SECOND));
            case LEVEL -> Component.translatable("enchantment.level." + (int) value);
            case NONE, BLOCKS -> Component.literal(decimal(value));
        };
    }

    // Whole numbers plainly, anything else to one decimal place
    private static String decimal(double value) {
        if (value == Math.rint(value)) return String.valueOf((long) value);
        String rounded = String.format(Locale.ROOT, "%.1f", value);
        return rounded.endsWith(".0") ? rounded.substring(0, rounded.length() - 2) : rounded;
    }
}
