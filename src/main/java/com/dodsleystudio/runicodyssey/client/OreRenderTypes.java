package com.dodsleystudio.runicodyssey.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import org.lwjgl.opengl.GL11;

import java.util.OptionalDouble;

public class OreRenderTypes extends RenderType {
    private OreRenderTypes(String n, VertexFormat f, VertexFormat.Mode m, int s, boolean a, boolean b, Runnable setup, Runnable clear) {
        super(n, f, m, s, a, b, setup, clear);
        throw new IllegalStateException("not instantiable");
    }

    // Vanilla's NO_DEPTH_TEST leaves the depth state untouched for its "always" function, so it has to be forced here.
    private static final LayeringStateShard SEE_THROUGH = new LayeringStateShard("runic_odyssey_see_through",
            () -> {
                RenderSystem.enableDepthTest();
                RenderSystem.depthFunc(GL11.GL_ALWAYS);
            },
            () -> RenderSystem.depthFunc(GL11.GL_LEQUAL));

    public static final RenderType LINES_NO_DEPTH = create(
            "runic_odyssey_ore_lines",
            DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES,
            1536, false, false,
            CompositeState.builder()
                    .setShaderState(RENDERTYPE_LINES_SHADER)
                    .setLineState(new LineStateShard(OptionalDouble.of(3.0)))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setLayeringState(SEE_THROUGH)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));
}