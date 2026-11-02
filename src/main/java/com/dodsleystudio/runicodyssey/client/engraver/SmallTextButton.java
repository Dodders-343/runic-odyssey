package com.dodsleystudio.runicodyssey.client.engraver;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A vanilla button with its label drawn at 0.75 scale */
public class SmallTextButton extends Button {
    private static final float TEXT_SCALE = 0.75F;

    public SmallTextButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    public void renderString(GuiGraphics graphics, Font font, int colour) {
        graphics.pose().pushPose();
        graphics.pose().translate(getX() + getWidth() / 2.0F, getY() + getHeight() / 2.0F, 0);
        graphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1.0F);
        // Centred on the button: drawCenteredString centres horizontally, and glyphs are 8px tall
        graphics.drawCenteredString(font, getMessage(), 0, -4, colour);
        graphics.pose().popPose();
    }
}
