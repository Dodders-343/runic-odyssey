package com.dodsleystudio.runicodyssey.client.engraver;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.menu.RunicEngraverMenu;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Map;

public class RunicEngraverScreen extends AbstractContainerScreen<RunicEngraverMenu> {
    private static final ResourceLocation MAIN_TEXTURE = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/gui/container/runic_engraver.png");

    private static final ResourceLocation ERROR_SPRITE = ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "container/runic_engraver/error");

    private static final Map<SpellDomain, ResourceLocation> DOMAIN_ICONS = Map.of(
                    SpellDomain.SAGE, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_sage_rune.png"),
                    SpellDomain.STONE, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_stone_rune.png"),
                    SpellDomain.FROST, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_frost_rune.png"),
                    SpellDomain.STORM, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_storm_rune.png"),
                    SpellDomain.TIDE, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_tide_rune.png"),
                    SpellDomain.FLAME, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_flame_rune.png"),
                    SpellDomain.VOID, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_void_rune.png"),
                    SpellDomain.SCULK, ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "textures/item/blank_sculk_rune.png")
    );

    private static final int RECIPE_TOGGLE_X = 8;
    private static final int RECIPE_TOGGLE_Y = 39;

    private final DomainRecipePanel recipePanel = new DomainRecipePanel(menu::knowsDomain);
    private ImageButton recipePanelToggle;

    public RunicEngraverScreen(RunicEngraverMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();

        if (recipePanel.isOpen()) {
            this.leftPos = (width - imageWidth - DomainRecipePanel.WIDTH) / 2 + DomainRecipePanel.WIDTH;
        }
        recipePanel.setPosition(leftPos - DomainRecipePanel.WIDTH, topPos);
        if (recipePanel.isOpen()) {
            recipePanel.createButtons().forEach(this::addRenderableWidget);
        }

        this.addRenderableWidget(Button.builder(Component.literal("-"), b -> sendPowerChange(-1))
                .bounds(leftPos + 27, topPos + 22, 10, 10)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> sendPowerChange(1))
                .bounds(leftPos + 85, topPos + 22, 10, 10)
                .build());

        this.recipePanelToggle = this.addRenderableWidget(new ImageButton(
                leftPos + RECIPE_TOGGLE_X, topPos + RECIPE_TOGGLE_Y, 20, 18,
                RecipeBookComponent.RECIPE_BUTTON_SPRITES, b -> toggleRecipePanel()));
        this.recipePanelToggle.setTooltip(Tooltip.create(Component.translatable("container.runic_odyssey.recipe_panel_toggle")));
        this.recipePanelToggle.visible = knowsAnyDomain();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        // Known domains reach the client shortly after the screen opens, so keep checking
        recipePanelToggle.visible = knowsAnyDomain();
    }

    private void toggleRecipePanel() {
        recipePanel.toggle();
        // re-runs init() so every widget moves when leftPos changes
        rebuildWidgets();
    }

    private boolean knowsAnyDomain() {
        for (SpellDomain domain : SpellDomain.values()) {
            if (menu.knowsDomain(domain)) {
                return true;
            }
        }
        return false;
    }

    /** Screen areas outside the engraver itself that recipe viewers (JEI) should keep clear of */
    public List<Rect2i> getRecipePanelAreas() {
        return recipePanel.area().map(List::of).orElse(List.of());
    }

    // Mouse input goes to the recipe panel first, so its scroller works
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return recipePanel.mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return recipePanel.mouseDragged(mouseY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        recipePanel.mouseReleased();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return recipePanel.mouseScrolled(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton)
                && !recipePanel.isMouseOver(mouseX, mouseY);
    }

    private void sendPowerChange(int delta) {
        int current = menu.getSyncedPower();
        int next = current + delta;
        this.minecraft.gameMode.handleInventoryButtonClick(menu.containerId, next);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.blit(MAIN_TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        recipePanel.renderBg(graphics, mouseX, mouseY);

        if (!menu.hasResult() && !menu.isInputEmpty()) {
            graphics.blitSprite(ERROR_SPRITE, x + 92, y + 38, 28, 21);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = leftPos;
        int y = topPos;

        int startX = x + 125;
        int startY = y + 11;

        int index = 0;

        for (SpellDomain domain : SpellDomain.values()) {
            int iconX = startX + (index / 2) * 10;
            int iconY = startY + (index % 2) * 10;

            graphics.blit(
                    DOMAIN_ICONS.get(domain),
                    iconX, iconY,
                    0, 0,
                    8, 8,
                    8, 8
            );

            boolean knowsDomain = menu.knowsDomain(domain);

            if (!knowsDomain) {
                // If not known, grey it out. Visual rep of player knowledge base.
                graphics.fill(iconX, iconY, iconX + 8, iconY + 8, 0x66000000);
            }

            if (mouseX >= iconX && mouseX < iconX + 8 && mouseY >= iconY && mouseY < iconY + 8) {
                if (!knowsDomain) {
                    graphics.renderTooltip(
                            font,
                            Component.translatable("container.runic_odyssey.domain_locked_tooltip"),
                            mouseX,
                            mouseY
                    );
                } else {
                    graphics.renderTooltip(
                            font,
                            domain.getDisplayName(),
                            mouseX,
                            mouseY);
                }
            }

            index++;
        }

        graphics.drawString(font, Component.translatable("container.runic_odyssey.runic_engraver.power", menu.getSyncedPower()), x + 41, y + 23, 0xFFFFFF, false);

        int xpCost = menu.getSyncedXpCost();
        if (xpCost > 0) {
            Component costText = Component.translatable("container.runic_odyssey.runic_engraver.cost", xpCost);
            int textWidth = font.width(costText);
            int boxX = (xpCost > 9) ? x + 62 : x + 66;
            int boxY = y + 69;
            int padding = 2;

            graphics.fill(
                    boxX - padding,
                    boxY - padding,
                    boxX + textWidth + padding,
                    boxY + font.lineHeight + padding,
                    0x4C000000 // translucent dark grey/black
            );

            int colour = menu.canAfford(this.minecraft.player) ? 0x80FF20 : 0xFC5454;
            graphics.drawString(font, costText, boxX, boxY, colour, true);
        }

        recipePanel.renderTooltip(graphics, mouseX, mouseY);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}