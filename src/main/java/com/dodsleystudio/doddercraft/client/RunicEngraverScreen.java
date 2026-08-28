package com.dodsleystudio.doddercraft.client;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.menu.RunicEngraverMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class RunicEngraverScreen extends AbstractContainerScreen<RunicEngraverMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/gui/container/runic_engraver.png");

    private static final ResourceLocation ERROR_SPRITE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "container/runic_engraver/error");

    public RunicEngraverScreen(RunicEngraverMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        this.addRenderableWidget(Button.builder(Component.literal("-"), b -> sendPowerChange(-1))
                .bounds(x + 51, y + 20, 10, 10)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> sendPowerChange(1))
                .bounds(x + 110, y + 20, 10, 10)
                .build());
    }

    private void sendPowerChange(int delta) {
        int current = menu.getSyncedPower();
        int next = current + delta;
        this.minecraft.gameMode.handleInventoryButtonClick(menu.containerId, next);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        graphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        if (!menu.hasResult() && !menu.isInputEmpty()) {
            graphics.blitSprite(ERROR_SPRITE, x + 92, y + 38, 28, 21);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        graphics.drawString(font, "Power: " + menu.getSyncedPower(), x + 65, y + 21, 0xFFFFFF, false);

        int xpCost = menu.getSyncedXpCost();
        if (xpCost > 0) {
            String costText = "Enchantment Cost: " + xpCost;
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

        this.renderTooltip(graphics, mouseX, mouseY);
    }
}