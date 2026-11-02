package com.dodsleystudio.runicodyssey.client.renderers;

import com.dodsleystudio.runicodyssey.spell.stone_domain.RaisedBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class RaisedBlockRenderer extends EntityRenderer<RaisedBlockEntity> {

    public RaisedBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(RaisedBlockEntity entity, float yaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        BlockState state = entity.getRenderState();
        if (state.isAir()) return;

        poseStack.pushPose();
        poseStack.translate(-0.5, 0, -0.5);

        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        dispatcher.getModelRenderer().tesselateBlock(
                entity.level(),
                dispatcher.getBlockModel(state),
                state,
                entity.blockPosition(),
                poseStack,
                buffer.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)),
                false,
                RandomSource.create(),
                state.getSeed(entity.blockPosition()),
                OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(RaisedBlockEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}