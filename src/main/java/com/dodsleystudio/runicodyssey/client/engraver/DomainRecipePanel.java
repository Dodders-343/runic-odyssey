package com.dodsleystudio.runicodyssey.client.engraver;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.recipe.RunicRecipeCache;
import com.dodsleystudio.runicodyssey.recipe.data.PowerCurve;
import com.dodsleystudio.runicodyssey.recipe.data.RunicEngravingRecipe;
import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpells;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public class DomainRecipePanel {
    public static final int WIDTH = 128;
    public static final int HEIGHT = 166;

    private static final ResourceLocation RECIPE_PANEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/gui/container/runic_engraver_recipe_panel.png");

    // "All" / "None" buttons
    private static final int SHOW_ALL_X = 68;
    private static final int SHOW_ALL_WIDTH = 20;
    private static final int HIDE_ALL_X = 89;
    private static final int HIDE_ALL_WIDTH = 28;
    private static final int ALL_BUTTONS_Y = 4;
    private static final int ALL_BUTTONS_HEIGHT = 8;

    // Domain filters
    private static final int FILTER_X = 12;
    private static final int FILTER_Y = 16;
    private static final int FILTER_GAP = 1;
    private static final int FILTER_CENTRE_GAP = 2;

    // Scroller Bar
    private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "container/runic_engraver/scroller");
    private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "container/runic_engraver/scroller_disabled");
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private static final int SCROLL_TRACK_X = 108;
    private static final int SCROLL_TRACK_Y = 33;
    private static final int SCROLL_TRACK_HEIGHT = 127;

    // Recipe list
    private static final int LIST_X = 8;
    private static final int LIST_Y = 33;
    private static final int LIST_WIDTH = 97;
    private static final int ROW_HEIGHT = 18;
    private static final int VISIBLE_ROWS = 7; // 7 rows of 18 fill the 127px scroll track, like vanilla's 18px slots
    private static final int ITEM_SIZE = 16; // full size, since scaling item sprites warps their pixels
    private static final int CATALYST_OFFSET = 18;
    private static final int NAME_OFFSET = 38;
    private static final float NAME_SCALE = 0.75F;
    private static final int NAME_WIDTH = (int) ((LIST_WIDTH - 3 - NAME_OFFSET) / NAME_SCALE);
    private static final int NAME_COLOUR_FALLBACK = 0xFFFFFF;
    private static final int ROW_HIGHLIGHT = 0x40FFFFFF;

    private final Predicate<SpellDomain> knowsDomain;

    private boolean open = false;
    private int left;
    private int top;

    // 0.0 = top of the list, 1.0 = bottom.
    private float scrollOffset = 0.0F;
    private boolean draggingScroller = false;
    
    private final List<DomainFilterButton> filterButtons = new ArrayList<>();
    private final Set<SpellDomain> hiddenDomains = EnumSet.noneOf(SpellDomain.class);

    public DomainRecipePanel(Predicate<SpellDomain> knowsDomain) {
        this.knowsDomain = knowsDomain;
        for (SpellDomain domain : SpellDomain.values()) {
            filterButtons.add(new DomainFilterButton(domain));
        }
    }

    public boolean isOpen() {
        return open;
    }

    public void toggle() {
        open = !open;
    }

    public void setPosition(int left, int top) {
        this.left = left;
        this.top = top;

        int centre = filterButtons.size() / 2;
        for (int i = 0; i < filterButtons.size(); i++) {
            int extraGap = i >= centre ? FILTER_CENTRE_GAP - FILTER_GAP : 0;
            int x = left + FILTER_X + i * (DomainFilterButton.SIZE + FILTER_GAP) + extraGap;
            filterButtons.get(i).setPosition(x, top + FILTER_Y);
        }
    }

    /** Vanilla-button widgets for the screen to add while the panel is open. Positioned from setPosition. */
    public List<Button> createButtons() {
        Button showAll = new SmallTextButton(left + SHOW_ALL_X, top + ALL_BUTTONS_Y, SHOW_ALL_WIDTH, ALL_BUTTONS_HEIGHT,
                Component.translatable("container.runic_odyssey.recipe_panel.show_all"), b -> showAllDomains());
        showAll.setTooltip(Tooltip.create(Component.translatable("container.runic_odyssey.recipe_panel.show_all.tooltip")));

        Button hideAll = new SmallTextButton(left + HIDE_ALL_X, top + ALL_BUTTONS_Y, HIDE_ALL_WIDTH, ALL_BUTTONS_HEIGHT,
                Component.translatable("container.runic_odyssey.recipe_panel.hide_all"), b -> hideAllDomains());
        hideAll.setTooltip(Tooltip.create(Component.translatable("container.runic_odyssey.recipe_panel.hide_all.tooltip")));

        return List.of(showAll, hideAll);
    }

    public void renderBg(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!open) return;

        graphics.blit(RECIPE_PANEL_TEXTURE, left, top, 0, 0, WIDTH, HEIGHT);

        List<RunicEngravingRecipe> recipes = visibleRecipes();

        int scrollerY = top + SCROLL_TRACK_Y + (int) (scrollerTravel() * scrollOffset);
        ResourceLocation scroller = canScroll(recipes) ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
        graphics.blitSprite(scroller, left + SCROLL_TRACK_X, scrollerY, SCROLLER_WIDTH, SCROLLER_HEIGHT);

        renderRows(graphics, recipes, mouseX, mouseY);

        for (DomainFilterButton filter : filterButtons) {
            SpellDomain domain = filter.domain();
            filter.render(graphics, knowsDomain.test(domain), !hiddenDomains.contains(domain), filter.isMouseOver(mouseX, mouseY));
        }
    }

    private void renderRows(GuiGraphics graphics, List<RunicEngravingRecipe> recipes, int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;
        int firstRow = firstVisibleRow(recipes);
        int hoveredIndex = hoveredIndex(recipes, mouseX, mouseY);

        for (int row = 0; row < Math.min(recipes.size() - firstRow, VISIBLE_ROWS); row++) {
            RunicEngravingRecipe recipe = recipes.get(firstRow + row);

            if (firstRow + row == hoveredIndex) {
                int highlightTop = top + LIST_Y + row * ROW_HEIGHT;
                graphics.fill(left + LIST_X, highlightTop, left + LIST_X + LIST_WIDTH, highlightTop + ROW_HEIGHT, ROW_HIGHLIGHT);
            }

            int rowX = left + LIST_X + 1;
            int rowTop = top + LIST_Y + row * ROW_HEIGHT;
            int itemY = rowTop + (ROW_HEIGHT - ITEM_SIZE) / 2;

            // The engravable rune and then the catalyst used to engrave it, with the least catalyst one rune needs
            ItemStack rune = recipe.result().copy();
            graphics.renderItem(rune, rowX, itemY);
            graphics.renderItemDecorations(font, rune, rowX, itemY);
            PowerCurve curve = recipe.powerCurve();
            ItemStack catalyst = new ItemStack(recipe.catalyst(), curve.catalystConsumedFor(curve.lowestPower()));
            graphics.renderItem(catalyst, rowX + CATALYST_OFFSET, itemY);
            graphics.renderItemDecorations(font, catalyst, rowX + CATALYST_OFFSET, itemY);

            // Spell name, centred against the row (wraps onto a second line if a future name is too long)
            graphics.pose().pushPose();
            graphics.pose().translate(rowX + NAME_OFFSET, rowTop, 0);
            graphics.pose().scale(NAME_SCALE, NAME_SCALE, 1.0F);

            List<FormattedCharSequence> lines = font.split(spellName(rune), NAME_WIDTH);
            int nameY = (int) ((ROW_HEIGHT / NAME_SCALE - lines.size() * font.lineHeight) / 2) + 1;
            for (int line = 0; line < lines.size(); line++) {
                OutlinedText.draw(graphics, font, lines.get(line), 0, nameY + line * font.lineHeight, nameColour(recipe));
            }

            graphics.pose().popPose();
        }
    }

    // === Filters ===
    private void showAllDomains() {
        hiddenDomains.clear();
        scrollOffset = 0.0F;
    }

    private void hideAllDomains() {
        for (SpellDomain domain : SpellDomain.values()) {
            if (knowsDomain.test(domain)) {
                hiddenDomains.add(domain);
            }
        }
        scrollOffset = 0.0F;
    }

    private void toggleFilter(SpellDomain domain) {
        if (!knowsDomain.test(domain)) return;

        if (!hiddenDomains.remove(domain)) {
            hiddenDomains.add(domain);
        }
        scrollOffset = 0.0F; // back to the top, since the list has changed
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!open) return;

        for (DomainFilterButton filter : filterButtons) {
            if (filter.isMouseOver(mouseX, mouseY)) {
                Font font = Minecraft.getInstance().font;
                graphics.renderTooltip(font, filter.tooltip(knowsDomain.test(filter.domain())), mouseX, mouseY);
                return;
            }
        }

        List<RunicEngravingRecipe> recipes = visibleRecipes();
        int hoveredIndex = hoveredIndex(recipes, mouseX, mouseY);
        if (hoveredIndex >= 0) {
            graphics.renderComponentTooltip(Minecraft.getInstance().font, recipeTooltip(recipes.get(hoveredIndex)), mouseX, mouseY);
        }
    }

    // === Recipe tooltips ===
    private int hoveredIndex(List<RunicEngravingRecipe> recipes, double mouseX, double mouseY) {
        if (!open || draggingScroller) return -1;

        int listLeft = left + LIST_X;
        int listTop = top + LIST_Y;
        if (mouseX < listLeft || mouseX >= listLeft + LIST_WIDTH || mouseY < listTop) return -1;

        int row = (int) ((mouseY - listTop) / ROW_HEIGHT);
        if (row >= VISIBLE_ROWS) return -1;

        int index = firstVisibleRow(recipes) + row;
        return index < recipes.size() ? index : -1;
    }

    private static List<Component> recipeTooltip(RunicEngravingRecipe recipe) {
        List<Component> lines = new ArrayList<>();
        lines.add(new ItemStack(recipe.catalyst()).getHoverName());
        for (Component detail : EngravingRecipeText.details(recipe)) {
            lines.add(detail.copy().withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("container.runic_odyssey.recipe_panel.costs", EngravingRecipeText.perCraft(recipe)));
        for (Component cost : EngravingRecipeText.levelCosts(recipe, Minecraft.getInstance().player)) {
            lines.add(cost.copy().withStyle(ChatFormatting.GRAY));
        }

        // Engraving first, then what the rune does
        List<Component> description = EngravingRecipeText.spellDescription(recipe);
        if (!description.isEmpty()) {
            lines.add(Component.empty());
            lines.addAll(description);
        }
        lines.addAll(EngravingRecipeText.spellStats(recipe));
        return lines;
    }

    // === Scrolling ===
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (!isMouseOver(mouseX, mouseY)) return false;

        List<RunicEngravingRecipe> recipes = visibleRecipes();
        if (canScroll(recipes)) {
            scrollOffset = Mth.clamp(scrollOffset - (float) scrollY / hiddenRows(recipes), 0.0F, 1.0F);
        }
        return true;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        draggingScroller = false;
        if (!open || button != 0) return false;

        for (DomainFilterButton filter : filterButtons) {
            if (filter.isMouseOver(mouseX, mouseY)) {
                toggleFilter(filter.domain());
                return true;
            }
        }

        int trackLeft = left + SCROLL_TRACK_X;
        int trackTop = top + SCROLL_TRACK_Y;
        if (mouseX >= trackLeft && mouseX < trackLeft + SCROLLER_WIDTH
                && mouseY >= trackTop && mouseY < trackTop + SCROLL_TRACK_HEIGHT) {
            draggingScroller = true;
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double mouseY) {
        if (!draggingScroller) return false;

        if (canScroll(visibleRecipes())) {
            // Keeps the middle of the scroller under the mouse
            float trackTop = top + SCROLL_TRACK_Y;
            scrollOffset = Mth.clamp(((float) mouseY - trackTop - SCROLLER_HEIGHT / 2.0F) / scrollerTravel(), 0.0F, 1.0F);
        }
        return true;
    }

    public void mouseReleased() {
        draggingScroller = false;
    }

    private static boolean canScroll(List<RunicEngravingRecipe> recipes) {
        return hiddenRows(recipes) > 0;
    }

    private static int hiddenRows(List<RunicEngravingRecipe> recipes) {
        return Math.max(0, recipes.size() - VISIBLE_ROWS);
    }

    private int firstVisibleRow(List<RunicEngravingRecipe> recipes) {
        return Math.round(scrollOffset * hiddenRows(recipes));
    }

    private static int scrollerTravel() {
        return SCROLL_TRACK_HEIGHT - SCROLLER_HEIGHT;
    }

    private List<RunicEngravingRecipe> visibleRecipes() {
        List<RunicEngravingRecipe> recipes = new ArrayList<>();
        for (SpellDomain domain : SpellDomain.values()) {
            if (knowsDomain.test(domain) && !hiddenDomains.contains(domain)) {
                recipes.addAll(RunicRecipeCache.allForDomain(domain));
            }
        }
        return recipes;
    }

    private static Component spellName(ItemStack rune) {
        ResourceLocation spellId = rune.get(ModDataComponents.SPELL.get());
        Spell spell = spellId != null ? ModSpells.get(spellId) : null;
        return spell != null ? spell.getDisplayName() : rune.getHoverName();
    }

    private static int nameColour(RunicEngravingRecipe recipe) {
        Integer colour = recipe.domain().getColor().getColor();
        return colour != null ? colour : NAME_COLOUR_FALLBACK;
    }

    /** The panel's screen area while open, e.g. for recipe viewers to keep clear of */
    public Optional<Rect2i> area() {
        return open ? Optional.of(new Rect2i(left, top, WIDTH, HEIGHT)) : Optional.empty();
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        return open
                && mouseX >= left && mouseX < left + WIDTH
                && mouseY >= top && mouseY < top + HEIGHT;
    }
}
