package dev.velix.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;

/** Textured quads sharing one texture: a whole string is a single element. Each quad is x0,y0,x1,y1,u0,v0,u1,v1. */
record QuadsState(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, float[] quads, int count,
                  int color, ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {
    @Override
    public void buildVertices(VertexConsumer out) {
        for (int i = 0; i < count * 8; i += 8) {
            float x0 = quads[i], y0 = quads[i + 1], x1 = quads[i + 2], y1 = quads[i + 3];
            float u0 = quads[i + 4], v0 = quads[i + 5], u1 = quads[i + 6], v1 = quads[i + 7];
            out.addVertexWith2DPose(pose, x0, y0).setUv(u0, v0).setColor(color);
            out.addVertexWith2DPose(pose, x0, y1).setUv(u0, v1).setColor(color);
            out.addVertexWith2DPose(pose, x1, y1).setUv(u1, v1).setColor(color);
            out.addVertexWith2DPose(pose, x1, y0).setUv(u1, v0).setColor(color);
        }
    }
}
