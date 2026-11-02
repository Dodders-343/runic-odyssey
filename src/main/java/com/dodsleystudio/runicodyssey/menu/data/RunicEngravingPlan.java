package com.dodsleystudio.runicodyssey.menu.data;

import com.dodsleystudio.runicodyssey.recipe.data.PowerCurve;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import net.minecraft.util.Mth;

public record RunicEngravingPlan(int power, int runesCraftable, int catalystUsed, int totalXpCost) {

    public static RunicEngravingPlan compute(RunicEngravingRecipe recipe, int catalystCount, int runeCount, int desiredPower) {
        PowerCurve curve = recipe.powerCurve();
        int effectivePower = capToAffordablePower(curve, catalystCount, desiredPower);
        int power = curve.fixedPower().orElseGet(() -> Mth.clamp(effectivePower, 1, curve.maxPower()));
        int perRune = recipe.catalystConsumedFor(power);
        if (perRune <= 0) return empty();

        int xpPerRune = recipe.xpCostFor(power);
        int runes = Math.min(catalystCount / perRune, runeCount);
        if (runes <= 0) return empty();

        return new RunicEngravingPlan(power, runes, runes * perRune, runes * xpPerRune);
    }

    /** Lowers the desired power to what the catalyst stack can pay for. Fixed-power recipes ignore it. */
    private static int capToAffordablePower(PowerCurve curve, int catalystCount, int desiredPower) {
        if (curve.fixedPower().isPresent()) return desiredPower;

        int achievableMax = Math.max(1, catalystCount / curve.catalystPerPower());
        int cappedMax = Math.min(curve.maxPower(), achievableMax);
        return Math.min(desiredPower, cappedMax);
    }

    /**
     * The catalyst and XP to charge when only {@code takenCount} of {@code fullCount} runes were taken
     * (e.g. the inventory couldn't hold them all). Rounds up, never exceeding the full plan.
     */
    public RunicEngravingPlan portionTaken(int takenCount, int fullCount) {
        // Full count should never be less than 1 if the process gets here
        fullCount = Math.max(fullCount, 1);
        if (takenCount >= fullCount) return this; // Common case: everything was taken.

        int catalyst = Mth.ceil(catalystUsed * (takenCount / (double) fullCount));
        catalyst = Math.min(catalyst, catalystUsed);

        int xp = Mth.ceil(totalXpCost * (takenCount / (double) fullCount));
        xp = Math.min(xp, totalXpCost);

        return new RunicEngravingPlan(power, takenCount, catalyst, xp);
    }

    public static RunicEngravingPlan empty() {
        return new RunicEngravingPlan(0, 0, 0, 0);
    }

    public boolean isEmpty() {
        return runesCraftable <= 0;
    }
}