package com.dodsleystudio.runicodyssey.client.renderers;

import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.block.blocks.DimensionDoorBlock;
import com.dodsleystudio.runicodyssey.block.entity.DimensionDoorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Placeholder: draws the doorway with the end portal's look until it gets its own texture. */
public class DimensionDoorRenderer implements BlockEntityRenderer<DimensionDoorBlockEntity> {
    private static final double HEIGHT = 2.0D;

    public DimensionDoorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(DimensionDoorBlockEntity door, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = door.getBlockState();
        if (!state.is(ModBlocks.DIMENSION_DOOR.get())) return;

        Direction facing = state.getValue(DimensionDoorBlock.FACING);

        Vec3 bottomLeft = DimensionDoorBlock.planePoint(facing, 0.0D, 0.0D);
        Vec3 bottomRight = DimensionDoorBlock.planePoint(facing, 1.0D, 0.0D);
        Vec3 topRight = DimensionDoorBlock.planePoint(facing, 1.0D, HEIGHT);
        Vec3 topLeft = DimensionDoorBlock.planePoint(facing, 0.0D, HEIGHT);

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = buffer.getBuffer(RenderType.endPortal());

        // Both windings, so it shows from either side whatever the render type culls
        quad(consumer, matrix, bottomLeft, bottomRight, topRight, topLeft);
        quad(consumer, matrix, topLeft, topRight, bottomRight, bottomLeft);
    }

    // The doorway is two blocks tall but this entity only lives in the lower one
    @Override
    public AABB getRenderBoundingBox(DimensionDoorBlockEntity door) {
        return new AABB(door.getBlockPos()).expandTowards(0.0D, 1.0D, 0.0D);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix, Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        vertex(consumer, matrix, a);
        vertex(consumer, matrix, b);
        vertex(consumer, matrix, c);
        vertex(consumer, matrix, d);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Vec3 point) {
        consumer.addVertex(matrix, (float) point.x, (float) point.y, (float) point.z);
    }
}
