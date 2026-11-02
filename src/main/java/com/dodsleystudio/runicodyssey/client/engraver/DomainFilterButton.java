package com.dodsleystudio.runicodyssey.client.engraver;

import com.dodsleystudio.runicodyssey.item.ModItems;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** One toggle in the recipe panel's header, showing or hiding a domain's recipes */
public class DomainFilterButton {
    public static final int SIZE = 12;

    private static final float ICON_SCALE = 0.75F; // 16px item -> 12px icon, matching the recipe rows

    // Placeholder look until the button has its own sprites
    private static final int SHOWN_BACKGROUND = 0xFF8B8B8B; // the panel's recess colour
    private static final int HIDDEN_OVERLAY = 0x88000000; // dims the icon
    private static final int LOCKED_OVERLAY = 0xAAC6C6C6; // washes the icon out with the panel colour
    private static final int HOVER_OUTLINE = 0xFFFFFFFF;
    private static final int OVERLAY_Z = 200; // above items, which render at z 150

    private final SpellDomain domain;
    private int x;
    private int y;

    public DomainFilterButton(SpellDomain domain) {
        this.domain = domain;
    }

    public SpellDomain domain() {
        return domain;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
    }

    /**
     * @param known whether the player knows this domain - unknown domains are greyed out and can't be toggled
     * @param shown whether this domain's recipes are currently shown
     */
    public void render(GuiGraphics graphics, boolean known, boolean shown, boolean hovered) {
        if (known && shown) {
            graphics.fill(x, y, x + SIZE, y + SIZE, SHOWN_BACKGROUND);
        }

        int iconOffset = (SIZE - Math.round(16 * ICON_SCALE)) / 2;
        graphics.pose().pushPose();
        graphics.pose().translate(x + iconOffset, y + iconOffset, 0);
        graphics.pose().scale(ICON_SCALE, ICON_SCALE, 1.0F);
        graphics.renderItem(new ItemStack(ModItems.getBlankRune(domain).get()), 0, 0);
        graphics.pose().popPose();

        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, OVERLAY_Z);
        if (!known) {
            graphics.fill(x, y, x + SIZE, y + SIZE, LOCKED_OVERLAY);
        } else if (!shown) {
            graphics.fill(x, y, x + SIZE, y + SIZE, HIDDEN_OVERLAY);
        }
        if (known && hovered) {
            graphics.renderOutline(x, y, SIZE, SIZE, HOVER_OUTLINE);
        }
        graphics.pose().popPose();
    }

    public Component tooltip(boolean known) {
        return known
                ? domain.getDisplayName()
                : Component.translatable("container.runic_odyssey.domain_locked_tooltip");
    }
}
