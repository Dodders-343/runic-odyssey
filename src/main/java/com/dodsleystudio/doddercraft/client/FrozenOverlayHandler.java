package com.dodsleystudio.doddercraft.client;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "doddercraft", value = Dist.CLIENT)
public class FrozenOverlayHandler {

    private static final ResourceLocation FROZEN_OVERLAY =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "textures/misc/frozen_overlay.png");

    @SubscribeEvent
    public static void onRenderGuiOverlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || !player.hasEffect(ModEffects.FROZEN)) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        graphics.setColor(1.0F, 1.0F, 1.0F, 0.6F);
        graphics.blit(FROZEN_OVERLAY, 0, 0, 0.0F, 0.0F, width, height, width, height);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
