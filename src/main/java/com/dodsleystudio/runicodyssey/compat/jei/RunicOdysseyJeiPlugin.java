package com.dodsleystudio.runicodyssey.compat.jei;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.client.engraver.RunicEngraverScreen;
import com.dodsleystudio.runicodyssey.item.ModItems;
import com.dodsleystudio.runicodyssey.recipe.ModRecipeTypes;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * JEI integration. Found by JEI through @JeiPlugin; nothing else in the mod references this package,
 * so the mod runs fine without JEI installed.
 */
@JeiPlugin
public class RunicOdysseyJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "jei_plugin");

    // The gap between the engraver's catalyst and output slots, relative to the engraver screen
    private static final int CLICK_AREA_X = 92;
    private static final int CLICK_AREA_Y = 38;
    private static final int CLICK_AREA_WIDTH = 28;
    private static final int CLICK_AREA_HEIGHT = 21;

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new RunicEngravingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        // Every recipe, including domains the player hasn't unlocked yet, grouped by domain like the recipe panel
        List<RecipeHolder<RunicEngravingRecipe>> recipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipeTypes.RUNIC_ENGRAVING.get())
                .stream()
                .sorted(Comparator.comparing((RecipeHolder<RunicEngravingRecipe> holder) -> holder.value().domain())
                        .thenComparing(holder -> holder.id().toString()))
                .toList();

        registration.addRecipes(RunicEngravingCategory.TYPE, recipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(RunicEngravingCategory.TYPE, ModItems.RUNIC_ENGRAVER);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(RunicEngraverScreen.class, new IGuiContainerHandler<>() {
            // Keeps JEI's item list clear of the recipe panel while it's open
            @Override
            public List<Rect2i> getGuiExtraAreas(RunicEngraverScreen screen) {
                return screen.getRecipePanelAreas();
            }

            // Clicking the arrow between the catalyst and output slots opens the Runic Engraving recipes
            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(RunicEngraverScreen screen, double mouseX, double mouseY) {
                return List.of(IGuiClickableArea.createBasic(
                        CLICK_AREA_X, CLICK_AREA_Y, CLICK_AREA_WIDTH, CLICK_AREA_HEIGHT, RunicEngravingCategory.TYPE));
            }
        });
    }
}
