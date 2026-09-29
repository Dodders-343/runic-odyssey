package com.dodsleystudio.doddercraft.client.engraver;

import com.dodsleystudio.doddercraft.recipe.data.PowerCurve;
import com.dodsleystudio.doddercraft.recipe.data.RunicEngravingRecipe;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Text describing a Runic Engraving recipe's costs, shared by the recipe panel and JEI so they always agree */
public final class EngravingRecipeText {

    private EngravingRecipeText() {}

    /** Minimum catalyst, how power scales with catalyst, and maximum power */
    public static List<Component> details(RunicEngravingRecipe recipe) {
        PowerCurve curve = recipe.powerCurve();

        Component minCatalyst = Component.translatable("container.doddercraft.recipe_panel.min_catalyst",
                curve.catalystConsumedFor(curve.lowestPower()));

        // Fixed-power recipes always engrave at the same power, however much catalyst is used
        Component powerScaling = curve.fixedPower().isPresent()
                ? Component.translatable("container.doddercraft.recipe_panel.fixed_power")
                : Component.translatable("container.doddercraft.recipe_panel.power_per_catalyst", curve.catalystPerPower());

        Component maxPower = Component.translatable("container.doddercraft.recipe_panel.max_power", curve.highestPower());

        return List.of(minCatalyst, powerScaling, maxPower);
    }
}
