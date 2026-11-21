package com.dodsleystudio.runicodyssey.menu.data;

import com.dodsleystudio.runicodyssey.recipe.data.PowerCurve;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import net.minecraft.util.Mth;

// One craft takes one lot of catalyst and XP and turns runesPerCraft blank runes into that many runes
public record RunicEngravingPlan(int power, int crafts, int runesPerCraft, int catalystPerCraft, int xpPointsPerCraft) {

    public static RunicEngravingPlan compute(RunicEngravingRecipe recipe, int catalystCount, int runeCount, int desiredPower) {
        PowerCurve curve = recipe.powerCurve();
        int effectivePower = capToAffordablePower(curve, catalystCount, desiredPower);
        int power = curve.fixedPower().orElseGet(() -> Mth.clamp(effectivePower, 1, curve.maxPower()));
        int catalystPerCraft = recipe.catalystConsumedFor(power);
        int runesPerCraft = recipe.result().getCount();
        if (catalystPerCraft <= 0 || runesPerCraft <= 0) return empty();

        // Whole crafts only: leftover blank runes stay in their slot
        int crafts = Math.min(catalystCount / catalystPerCraft, runeCount / runesPerCraft);
        if (crafts <= 0) return empty();

        return new RunicEngravingPlan(power, crafts, runesPerCraft, catalystPerCraft, recipe.xpPointsFor(power));
    }

    /** Lowers the desired power to what the catalyst stack can pay for. Fixed-power recipes ignore it. */
    private static int capToAffordablePower(PowerCurve curve, int catalystCount, int desiredPower) {
        if (curve.fixedPower().isPresent()) return desiredPower;

        int achievableMax = Math.max(1, catalystCount / curve.catalystPerPower());
        int cappedMax = Math.min(curve.maxPower(), achievableMax);
        return Math.min(desiredPower, cappedMax);
    }

    /**
     * The part of this plan to charge when only {@code takenRunes} runes were taken (e.g. the inventory
     * couldn't hold them all). Rounds up to whole crafts, never exceeding the full plan.
     */
    public RunicEngravingPlan portionTaken(int takenRunes) {
        int takenCrafts = Math.min(crafts, Mth.positiveCeilDiv(Math.max(takenRunes, 0), runesPerCraft));
        return new RunicEngravingPlan(power, takenCrafts, runesPerCraft, catalystPerCraft, xpPointsPerCraft);
    }

    // Rounds a rune count up to whole crafts, capped at what this plan makes. The client has no plan, so it passes
    // counts through and the server corrects them
    public int wholeCraftRunes(int runes) {
        if (isEmpty()) return runes;
        return Math.min(runesCraftable(), Mth.positiveCeilDiv(Math.max(runes, 0), runesPerCraft) * runesPerCraft);
    }

    public int runesCraftable() {
        return crafts * runesPerCraft;
    }

    public int catalystUsed() {
        return crafts * catalystPerCraft;
    }

    public int totalXpPoints() {
        return crafts * xpPointsPerCraft;
    }

    public static RunicEngravingPlan empty() {
        return new RunicEngravingPlan(0, 0, 1, 0, 0);
    }

    public boolean isEmpty() {
        return crafts <= 0;
    }
}
