package com.dodsleystudio.runicodyssey.client;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.List;

@EventBusSubscriber(modid = RunicOdyssey.MODID, value = Dist.CLIENT)
public class ClientOreVision {
    private static List<BlockPos> positions = List.of();
    private static long expiresAt = 0;

    public static void show(List<BlockPos> newPositions, int durationTicks) {
        positions = newPositions;
        expiresAt = Minecraft.getInstance().level.getGameTime() + durationTicks;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Level level = Minecraft.getInstance().level;
        if (level == null || positions.isEmpty()) return;
        if (level.getGameTime() > expiresAt) { positions = List.of(); return; }

        PoseStack pose = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(OreRenderTypes.LINES_NO_DEPTH);

        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        for (BlockPos pos : positions) {
            // Roughly #FFBC5E which is similar to glowstone
            LevelRenderer.renderLineBox(pose, lines, new AABB(pos), 1.0f, 0.74f, 0.37f, 1.0f);
        }
        pose.popPose();
        buffers.endBatch(OreRenderTypes.LINES_NO_DEPTH);
    }
}