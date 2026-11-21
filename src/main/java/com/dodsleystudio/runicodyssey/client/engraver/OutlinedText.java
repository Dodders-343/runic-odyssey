package com.dodsleystudio.runicodyssey.client.engraver;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Unit;

import java.util.Optional;

/** Domain-coloured text drawn with a dark outline, so colours like STONE's grey never read as disabled text */
public final class OutlinedText {
    // The outline is the text's own colour darkened, like glowing sign text, so it tints rather than rings
    private static final float OUTLINE_BRIGHTNESS = 0.45F;

    private OutlinedText() {}

    public static void draw(GuiGraphics graphics, Font font, FormattedCharSequence text, int x, int y, int colour) {
        font.drawInBatch8xOutline(text, x, y, colour, darken(colour), graphics.pose().last().pose(),
                graphics.bufferSource(), LightTexture.FULL_BRIGHT);
        graphics.flush();
    }

    private static int darken(int colour) {
        int red = (int) (((colour >> 16) & 0xFF) * OUTLINE_BRIGHTNESS);
        int green = (int) (((colour >> 8) & 0xFF) * OUTLINE_BRIGHTNESS);
        int blue = (int) ((colour & 0xFF) * OUTLINE_BRIGHTNESS);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    // Only the coloured parts (e.g. a domain name inside a sentence) are outlined; the rest is drawn plainly
    public static void drawColouredParts(GuiGraphics graphics, Font font, Component text, int x, int y, int plainColour) {
        int[] cursor = {x};
        text.visit((style, part) -> {
            FormattedCharSequence sequence = FormattedCharSequence.forward(part, style);
            if (style.getColor() != null) {
                draw(graphics, font, sequence, cursor[0], y, style.getColor().getValue());
            } else {
                graphics.drawString(font, sequence, cursor[0], y, plainColour, false);
            }
            cursor[0] += font.width(FormattedText.of(part, style));
            return Optional.<Unit>empty();
        }, Style.EMPTY);
    }
}
