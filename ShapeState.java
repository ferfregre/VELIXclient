package dev.velix.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;

/** One quad = one rounded rectangle (or glow), coloured left to right. */
record ShapeState(Matrix3x2f pose, float x, float y, float w, float h, float radius, int spread,
                  int left, int right, ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {
    @Override
    public void buildVertices(VertexConsumer out) {
        float p = spread + 1;
        vertex(out, x - p, y - p, left);
        vertex(out, x - p, y + h + p, left);
        vertex(out, x + w + p, y + h + p, right);
        vertex(out, x + w + p, y - p, right);
    }

    private void vertex(VertexConsumer out, float px, float py, int color) {
        out.addVertexWith2DPose(pose, px, py)
                .setColor(color)
                .setUv(px - x - w / 2, py - y - h / 2)
                .setUv3(w / 2, h / 2)
                .setLineWidth(radius)
                .setUv1(spread, 0);
    }

    @Override
    public RenderPipeline pipeline() { return Pipelines.SHAPE; }

    @Override
    public TextureSetup textureSetup() { return TextureSetup.noTexture(); }
}
