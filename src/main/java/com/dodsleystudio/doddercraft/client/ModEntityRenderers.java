package com.dodsleystudio.doddercraft.client;

import com.dodsleystudio.doddercraft.client.renderers.RaisedBlockRenderer;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = "doddercraft", value = Dist.CLIENT)
public class ModEntityRenderers {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModSpellEntities.RAISED_BLOCK.get(), RaisedBlockRenderer::new);

        event.registerEntityRenderer(ModSpellEntities.FREEZING_SPHERE_PROJECTILE.get(), ThrownItemRenderer::new);
    }


}
