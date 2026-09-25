package com.dodsleystudio.doddercraft.client;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.menu.RunicEngraverMenu;
import com.dodsleystudio.doddercraft.spell.core.SpellDomain;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.Map;

public class RunicEngraverScreen extends AbstractContainerScreen<RunicEngraverMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/gui/container/runic_engraver.png");

    private static final ResourceLocation ERROR_SPRITE =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "container/runic_engraver/error");

    private static final Map<SpellDomain, ResourceLocation> DOMAIN_ICONS =
            Map.of(
                    SpellDomain.SAGE,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/sage_rune.png"),

                    SpellDomain.FLAME,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/flame_rune.png"),

                    SpellDomain.FROST,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/frost_rune.png"),

                    SpellDomain.STORM,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/storm_rune.png"),

                    SpellDomain.TIDE,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/tide_rune.png"),

                    SpellDomain.STONE,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/stone_rune.png"),

                    SpellDomain.VOID,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/void_rune.png"),

                    SpellDomain.SCULK,
                    ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/item/sculk_rune.png")
            );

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
                .bounds(x + 27, y + 22, 10, 10)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> sendPowerChange(1))
                .bounds(x + 85, y + 22, 10, 10)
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
                            Component.translatable("container.doddercraft.domain_locked_tooltip"),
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

        graphics.drawString(font, "Power: " + menu.getSyncedPower(), x + 41, y + 23, 0xFFFFFF, false);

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