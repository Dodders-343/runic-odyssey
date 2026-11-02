package com.dodsleystudio.runicodyssey.compat.jei;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.client.engraver.EngravingRecipeText;
import com.dodsleystudio.runicodyssey.client.engraver.OutlinedText;
import com.dodsleystudio.runicodyssey.item.ModItems;
import com.dodsleystudio.runicodyssey.recipe.data.PowerCurve;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import com.mojang.datafixers.util.Either;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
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
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.List;

/** Shows a Runic Engraving recipe in JEI: blank rune + catalyst -> rune, with its costs below */
public class RunicEngravingCategory implements IRecipeCategory<RecipeHolder<RunicEngravingRecipe>> {
    public static final RecipeType<RecipeHolder<RunicEngravingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "runic_engraving"));

    private static final int WIDTH = 140; // fits the longest line, e.g. "Requires the FLAME Domain" (133px)
    private static final int HEIGHT = 72; // up to 5 text lines below the slot row

    // Slot row, centred: [blank rune] + [catalyst] -> [rune]. Positions are where each item is drawn;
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

    // Cost table: a heading row, then one row for the lowest power and one for the highest
    private static final int TABLE_ROW = 2;
    private static final int POWER_COLUMN = 20;
    private static final int CATALYST_COLUMN = 70;
    private static final int XP_COLUMN = 120;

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
        return Component.translatable("jei.runic_odyssey.runic_engraving");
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
                .addItemStack(new ItemStack(ModItems.getBlankRune(recipe.domain()).get(), recipe.result().getCount()));

        // The catalyst needed for the lowest power
        builder.addInputSlot(CATALYST_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(recipe.catalyst(), curve.catalystConsumedFor(curve.lowestPower())));

        builder.addOutputSlot(OUTPUT_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(recipe.result().copy())
                .addRichTooltipCallback((slot, tooltip) -> showPowerRange(recipe, tooltip));
    }

    // The output rune's own tooltip shows its default power, 1. Swap those lines for the recipe's whole range, in the
    // same place, or add the range at the end if they can't be found
    private static void showPowerRange(RunicEngravingRecipe recipe, ITooltipBuilder tooltip) {
        List<Component> range = new ArrayList<>(EngravingRecipeText.spellDescription(recipe));
        range.addAll(EngravingRecipeText.spellStats(recipe));

        List<Either<FormattedText, TooltipComponent>> lines = tooltip.getLines();
        List<Component> powerOne = EngravingRecipeText.outputSpellLines(recipe);
        int start = indexOf(lines, powerOne);
        if (start < 0) {
            tooltip.addAll(range);
            return;
        }

        lines.subList(start, start + powerOne.size()).clear();
        lines.addAll(start, range.stream().map(line -> Either.<FormattedText, TooltipComponent>left(line)).toList());
    }

    private static int indexOf(List<Either<FormattedText, TooltipComponent>> lines, List<Component> wanted) {
        if (wanted.isEmpty()) return -1;
        for (int start = 0; start + wanted.size() <= lines.size(); start++) {
            boolean matches = true;
            for (int i = 0; i < wanted.size() && matches; i++) {
                Component expected = wanted.get(i);
                matches = lines.get(start + i).left().map(expected::equals).orElse(false);
            }
            if (matches) return start;
        }
        return -1;
    }

    @Override
    public void draw(RecipeHolder<RunicEngravingRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        plus.draw(graphics, PLUS_X, PLUS_Y);
        arrow.draw(graphics, ARROW_X, SLOT_Y);

        RunicEngravingRecipe recipe = holder.value();
        PowerCurve curve = recipe.powerCurve();
        Font font = Minecraft.getInstance().font;

        // JEI shows every recipe, so this part defines the part the player will have to unlock
        OutlinedText.drawColouredParts(graphics, font,
                Component.translatable("jei.runic_odyssey.runic_engraving.requires_domain", recipe.domain().getDisplayName()),
                0, TEXT_Y, TEXT_COLOUR);

        Component powerScaling = curve.fixedPower().isPresent()
                ? Component.translatable("container.runic_odyssey.recipe_panel.fixed_power")
                : Component.translatable("container.runic_odyssey.recipe_panel.power_per_catalyst", curve.catalystPerPower());
        drawLine(graphics, font, powerScaling, 1);

        drawRow(graphics, font, TABLE_ROW,
                Component.translatable("jei.runic_odyssey.runic_engraving.table.power"),
                Component.translatable("jei.runic_odyssey.runic_engraving.table.catalyst"),
                Component.translatable("jei.runic_odyssey.runic_engraving.table.xp"));

        List<Integer> powers = EngravingRecipeText.shownPowers(curve);
        for (int i = 0; i < powers.size(); i++) {
            int power = powers.get(i);
            drawRow(graphics, font, TABLE_ROW + 1 + i,
                    Component.literal(String.valueOf(power)),
                    Component.literal(String.valueOf(curve.catalystConsumedFor(power))),
                    Component.literal(String.valueOf(curve.xpPointsFor(power))));
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<RunicEngravingRecipe> holder, IRecipeSlotsView slots, double mouseX, double mouseY) {
        RunicEngravingRecipe recipe = holder.value();
        PowerCurve curve = recipe.powerCurve();
        int tableTop = TEXT_Y + TABLE_ROW * LINE_HEIGHT;
        int tableBottom = TEXT_Y + (TABLE_ROW + 1 + EngravingRecipeText.shownPowers(curve).size()) * LINE_HEIGHT;
        if (mouseY < tableTop || mouseY >= tableBottom) return;

        tooltip.add(Component.translatable("jei.runic_odyssey.runic_engraving.tooltip.costs", EngravingRecipeText.perCraft(recipe)));
        tooltip.addAll(EngravingRecipeText.levelCosts(recipe, Minecraft.getInstance().player));
    }

    private static void drawLine(GuiGraphics graphics, Font font, Component text, int line) {
        graphics.drawString(font, text, 0, TEXT_Y + line * LINE_HEIGHT, TEXT_COLOUR, false);
    }

    // Each cell is centred on its column so the numbers line up under their headings
    private static void drawRow(GuiGraphics graphics, Font font, int line, Component power, Component catalyst, Component xp) {
        int y = TEXT_Y + line * LINE_HEIGHT;
        graphics.drawString(font, power, POWER_COLUMN - font.width(power) / 2, y, TEXT_COLOUR, false);
        graphics.drawString(font, catalyst, CATALYST_COLUMN - font.width(catalyst) / 2, y, TEXT_COLOUR, false);
        graphics.drawString(font, xp, XP_COLUMN - font.width(xp) / 2, y, TEXT_COLOUR, false);
    }
}
