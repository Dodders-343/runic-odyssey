package com.dodsleystudio.doddercraft.compat.jei;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.client.engraver.EngravingRecipeText;
import com.dodsleystudio.doddercraft.item.ModItems;
import com.dodsleystudio.doddercraft.recipe.data.PowerCurve;
import com.dodsleystudio.doddercraft.recipe.data.RunicEngravingRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.List;

/** Shows a Runic Engraving recipe in JEI: blank rune + catalyst -> rune, with its costs below */
public class RunicEngravingCategory implements IRecipeCategory<RecipeHolder<RunicEngravingRecipe>> {
    public static final RecipeType<RecipeHolder<RunicEngravingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "runic_engraving"));

    private static final int WIDTH = 140; // fits the longest line, e.g. "Requires the FLAME Domain" (133px)
    private static final int HEIGHT = 72;

    // Slot row, centred: [blank rune] + [catalyst] -> [rune]. Positions are where each item is drawn;
    // JEI's slot background sits 1px outside that.
    private static final int ROW_X = (WIDTH - 103) / 2; // the slot row is 103px wide
    private static final int SLOT_Y = 1;
    private static final int BLANK_RUNE_X = ROW_X + 1;
    private static final int PLUS_X = ROW_X + 21;
    private static final int PLUS_Y = 3;
    private static final int CATALYST_X = ROW_X + 37;
    private static final int ARROW_X = ROW_X + 57;
    private static final int OUTPUT_X = ROW_X + 86;

    private static final int TEXT_Y = 22;
    private static final int LINE_HEIGHT = 10;
    private static final int TEXT_COLOUR = 0xFF404040; // JEI's usual dark grey

    private final IDrawable icon;
    private final IDrawableStatic arrow;
    private final IDrawableStatic plus;

    public RunicEngravingCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModItems.RUNIC_ENGRAVER);
        this.arrow = guiHelper.getRecipeArrow();
        this.plus = guiHelper.getRecipePlusSign();
    }

    @Override
    public RecipeType<RecipeHolder<RunicEngravingRecipe>> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.doddercraft.runic_engraving");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<RunicEngravingRecipe> holder, IFocusGroup focuses) {
        RunicEngravingRecipe recipe = holder.value();
        PowerCurve curve = recipe.powerCurve();

        builder.addInputSlot(BLANK_RUNE_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(ModItems.getBlankRune(recipe.domain()).get()));

        // The catalyst needed for the lowest power
        builder.addInputSlot(CATALYST_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(recipe.catalyst(), curve.catalystConsumedFor(curve.lowestPower())));

        builder.addOutputSlot(OUTPUT_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(recipe.result()));
    }

    @Override
    public void draw(RecipeHolder<RunicEngravingRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        plus.draw(graphics, PLUS_X, PLUS_Y);
        arrow.draw(graphics, ARROW_X, SLOT_Y);

        Font font = Minecraft.getInstance().font;
        List<Component> lines = textLines(holder.value());
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), 0, TEXT_Y + i * LINE_HEIGHT, TEXT_COLOUR, false);
        }
    }

    private static List<Component> textLines(RunicEngravingRecipe recipe) {
        PowerCurve curve = recipe.powerCurve();
        List<Component> lines = new ArrayList<>();

        // JEI shows every recipe, so say which domain has to be unlocked to engrave it
        lines.add(Component.translatable("jei.doddercraft.runic_engraving.requires_domain", recipe.domain().getDisplayName()));
        lines.addAll(EngravingRecipeText.details(recipe));

        int lowestCost = curve.xpCostFor(curve.lowestPower());
        int highestCost = curve.xpCostFor(curve.highestPower());
        String cost = lowestCost == highestCost ? String.valueOf(lowestCost) : lowestCost + "-" + highestCost;
        lines.add(Component.translatable("container.doddercraft.runic_engraver.cost", cost));

        return lines;
    }
}
