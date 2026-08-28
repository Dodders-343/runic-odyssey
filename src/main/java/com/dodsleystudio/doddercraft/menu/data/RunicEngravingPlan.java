package com.dodsleystudio.doddercraft.menu.data;

import com.dodsleystudio.doddercraft.recipe.data.PowerCurve;
import com.dodsleystudio.doddercraft.recipe.data.RunicEngravingRecipe;
import net.minecraft.util.Mth;

public record RunicEngravingPlan(int power, int runesCraftable, int catalystUsed, int totalXpCost) {

    public static RunicEngravingPlan compute(RunicEngravingRecipe recipe, int catalystCount, int runeCount, int desiredPower) {
        PowerCurve curve = recipe.powerCurve();
        int power = curve.fixedPower().orElseGet(() -> Mth.clamp(desiredPower, 1, curve.maxPower()));
        int perRune = recipe.catalystConsumedFor(power);
        if (perRune <= 0) return empty();

        int xpPerRune = recipe.xpCostFor(power);
        int runes = Math.min(catalystCount / perRune, runeCount);
        if (runes <= 0) return empty();

        return new RunicEngravingPlan(power, runes, runes * perRune, runes * xpPerRune);
    }

    public static RunicEngravingPlan empty() {
        return new RunicEngravingPlan(0, 0, 0, 0);
    }

    public boolean isEmpty() {
        return runesCraftable <= 0;
    }
}