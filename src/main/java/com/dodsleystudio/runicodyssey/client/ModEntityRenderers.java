package com.dodsleystudio.runicodyssey.client;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlockEntities;
import com.dodsleystudio.runicodyssey.client.renderers.DimensionDoorRenderer;
import com.dodsleystudio.runicodyssey.client.renderers.DragonsBreathProjectileRenderer;
import com.dodsleystudio.runicodyssey.client.renderers.RaisedBlockRenderer;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.client.renderer.entity.SnowGolemRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID, value = Dist.CLIENT)
public class ModEntityRenderers {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModSpellEntities.RAISED_BLOCK.get(), RaisedBlockRenderer::new);

        event.registerEntityRenderer(ModSpellEntities.FREEZING_SPHERE_PROJECTILE.get(),
                context -> new ThrownItemRenderer<>(context, 1.5F, true));

        event.registerEntityRenderer(ModSpellEntities.DRAGONS_BREATH_PROJECTILE.get(), DragonsBreathProjectileRenderer::new);

        event.registerEntityRenderer(ModSpellEntities.SUMMONED_SNOW_GOLEM.get(), SnowGolemRenderer::new);
        event.registerEntityRenderer(ModSpellEntities.FROST_SNOWBALL.get(), ThrownItemRenderer::new);

        event.registerEntityRenderer(ModSpellEntities.SUMMONED_BREEZE.get(), BreezeRenderer::new);

        event.registerEntityRenderer(ModSpellEntities.SUMMONED_GUARDIAN.get(), GuardianRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntities.DIMENSION_DOOR.get(), DimensionDoorRenderer::new);
    }

}
