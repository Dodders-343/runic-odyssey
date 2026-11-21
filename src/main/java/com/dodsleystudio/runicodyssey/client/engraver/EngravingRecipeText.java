package com.dodsleystudio.runicodyssey.client.engraver;

import com.dodsleystudio.runicodyssey.item.items.RuneItem;
import com.dodsleystudio.runicodyssey.recipe.data.PowerCurve;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.common.ExperienceCalcUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellStatText;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpells;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/** Text describing a Runic Engraving recipe's costs, shared by the recipe panel and JEI so they always agree */
public final class EngravingRecipeText {
    private EngravingRecipeText() {}

    // A point cost as a rough number of levels, like "~3" or "~3.5": what it would take off this player's bar or, when
    // they can't afford it or there is no player, the level it takes to reach that many points from zero
    public static String approximateLevels(@Nullable Player player, int points) {
        // Uses maths tilde U+223C
        return "∼" + nearestHalf(levelsFor(player, points));
    }

    private static double levelsFor(@Nullable Player player, int points) {
        return player != null && ExperienceCalcUtil.canSpend(player, points)
                ? ExperienceCalcUtil.getLevelsSpent(player, points)
                : ExperienceCalcUtil.getLevelsForExperience(points);
    }

    // Below one level costs keep a decimal, at least 0.1 so a real cost never reads as ~0; from there, nearest half
    private static String nearestHalf(double levels) {
        if (levels < 0.95) return String.format(Locale.ROOT, "%.1f", Math.max(0.1, levels));
        long halves = Math.round(levels * 2);
        return halves % 2 == 0 ? String.valueOf(halves / 2) : halves / 2 + ".5";
    }

    // "per rune", or "per craft of 4 runes" for recipes that make several runes for one lot of catalyst and XP
    public static Component perCraft(RunicEngravingRecipe recipe) {
        int runes = recipe.result().getCount();
        return runes > 1
                ? Component.translatable("container.runic_odyssey.engraving.per_craft", runes)
                : Component.translatable("container.runic_odyssey.engraving.per_rune");
    }

    // The lowest power and, when it differs, the highest: the two ends of a recipe's cost range
    public static List<Integer> shownPowers(PowerCurve curve) {
        return curve.lowestPower() == curve.highestPower()
                ? List.of(curve.lowestPower())
                : List.of(curve.lowestPower(), curve.highestPower());
    }

    // One line per shown power. The same points are worth fewer levels the higher the player is, so this is measured
    // against whoever is looking
    public static List<Component> levelCosts(RunicEngravingRecipe recipe, @Nullable Player player) {
        PowerCurve curve = recipe.powerCurve();
        return shownPowers(curve).stream().<Component>map(power -> {
            int points = curve.xpPointsFor(power);
            return player != null && ExperienceCalcUtil.canSpend(player, points)
                    ? Component.translatable("container.runic_odyssey.engraving.levels", power, approximateLevels(player, points))
                    : Component.translatable("container.runic_odyssey.engraving.requires_level", power,
                            (int) Math.ceil(ExperienceCalcUtil.getLevelsForExperience(points)));
        }).toList();
    }

    // The rune's description and notes across every power the recipe can engrave
    public static List<Component> spellDescription(RunicEngravingRecipe recipe) {
        Spell spell = spell(recipe);
        if (spell == null) return List.of();
        PowerCurve curve = recipe.powerCurve();
        return SpellStatText.descriptionLines(spell, curve.lowestPower(), curve.highestPower());
    }

    // A blank line, then the rune's stats across every power the recipe can engrave
    public static List<Component> spellStats(RunicEngravingRecipe recipe) {
        Spell spell = spell(recipe);
        if (spell == null) return List.of();
        PowerCurve curve = recipe.powerCurve();
        return SpellStatText.statLines(spell, curve.lowestPower(), curve.highestPower());
    }

    // What the rune's own tooltip says about the recipe's output: its default power and the spell at that power
    public static List<Component> outputSpellLines(RunicEngravingRecipe recipe) {
        return RuneItem.powerAndSpellLines(recipe.result());
    }

    @Nullable
    private static Spell spell(RunicEngravingRecipe recipe) {
        ResourceLocation spellId = recipe.result().get(ModDataComponents.SPELL.get());
        return spellId != null ? ModSpells.get(spellId) : null;
    }

    /** How power scales with catalyst, and runes per craft when it's more than one */
    public static List<Component> details(RunicEngravingRecipe recipe) {
        PowerCurve curve = recipe.powerCurve();

        // Fixed-power recipes always engrave at the same power, however much catalyst is used
        Component powerScaling = curve.fixedPower().isPresent()
                ? Component.translatable("container.runic_odyssey.recipe_panel.fixed_power")
                : Component.translatable("container.runic_odyssey.recipe_panel.power_per_catalyst", curve.catalystPerPower());

        int runesPerCraft = recipe.result().getCount();
        if (runesPerCraft <= 1) return List.of(powerScaling);
        return List.of(powerScaling,
                Component.translatable("container.runic_odyssey.recipe_panel.runes_per_craft", runesPerCraft));
    }
}
