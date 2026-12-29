package dev.velix.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2f;

/** Drawing in design units on top of VELIX shaders. */
public final class Draw {
    public static final int ACCENT = 0xFF3D7BFF, ACCENT2 = 0xFF6FE3FF, TEXT = 0xFFF2F5FF, MUTED = 0xFF7F879C,
            PANEL = 0xF20E1016, CARD = 0xFF151821, LINE = 0xFF232734;

    public final float k, ox, oy;
    public float alpha = 1f;
    private final GuiGraphicsExtractor g;
    private final float guiScale;

    private Draw(GuiGraphicsExtractor g, float k, float ox, float oy) {
        this.g = g;
        this.guiScale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        this.k = k;
        this.ox = ox;
        this.oy = oy;
    }

    /** A w×h canvas centred in the window, moved by dx/dy pixels. */
    public static Draw centred(GuiGraphicsExtractor g, float w, float h, float zoom, float dx, float dy) {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        float sw = g.guiWidth() * scale, sh = g.guiHeight() * scale;
        float k = Math.min(sw * 0.86f / w, sh * 0.86f / h) * zoom;
        return new Draw(g, k, Math.round((sw - w * k) / 2 + dx), Math.round((sh - h * k) / 2 + dy));
    }

    /** Units anchored to the top-left corner, scaled with window height. */
    public static Draw screen(GuiGraphicsExtractor g) {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        return new Draw(g, Math.max(1.25f, g.guiHeight() * scale / 540f), 0, 0);
    }

    public float screenWidth() { return g.guiWidth() * guiScale / k; }
    public float screenHeight() { return g.guiHeight() * guiScale / k; }

    public void begin() { g.pose().pushMatrix(); g.pose().scale(1f / guiScale, 1f / guiScale); }
    public void end() { g.pose().popMatrix(); }

    public float mx(double m) { return ((float) m * guiScale - ox) / k; }
    public float my(double m) { return ((float) m * guiScale - oy) / k; }

    private float px(float x) { return ox + x * k; }
    private float py(float y) { return oy + y * k; }

    private int fade(int c) { return (Math.round((c >>> 24) * alpha) << 24) | (c & 0xFFFFFF); }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s < 32; s += 8) {
            int x = (a >>> s) & 255, y = (b >>> s) & 255;
            out |= Math.round(x + (y - x) * t) << s;
        }
        return out;
    }

    private ScreenRectangle bounds(float x0, float y0, float x1, float y1, Matrix3x2f pose, ScreenRectangle scissor) {
        int bx = (int) Math.floor(x0), by = (int) Math.floor(y0);
        ScreenRectangle r = new ScreenRectangle(bx, by, (int) Math.ceil(x1) - bx, (int) Math.ceil(y1) - by)
                .transformMaxBounds(pose);
        return scissor == null ? r : scissor.intersection(r);
    }

    private void shape(float x, float y, float w, float h, float r, float spread, int left, int right) {
        float X = px(x), Y = py(y), Wp = w * k, Hp = h * k;
        if (Wp <= 0 || Hp <= 0) return;
        int s = Math.round(spread * k);
        float radius = Math.min(r * k, Math.min(Wp, Hp) / 2);
        Matrix3x2f pose = new Matrix3x2f(g.pose());
        ScreenRectangle scissor = g.scissorStack.peek();
        ScreenRectangle b = bounds(X - s - 1, Y - s - 1, X + Wp + s + 1, Y + Hp + s + 1, pose, scissor);
        if (b == null) return;
        g.guiRenderState.addGuiElement(new ShapeState(pose, X, Y, Wp, Hp, radius, s, fade(left), fade(right), scissor, b));
    }

    public void rect(float x, float y, float w, float h, float r, int color) { shape(x, y, w, h, r, 0, color, color); }
    public void gradient(float x, float y, float w, float h, float r, int left, int right) { shape(x, y, w, h, r, 0, left, right); }
    public void glow(float x, float y, float w, float h, float r, float spread, int color) { shape(x, y, w, h, r, spread, color, color); }

    public boolean hover(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public float width(String s, float size, boolean bold) {
        return (bold ? VelixFont.BOLD : VelixFont.REGULAR).width(s) * size;
    }

    private void quads(RenderPipeline pipeline, String texture, float[] q, int n, int color,
                       float x0, float y0, float x1, float y1) {
        Matrix3x2f pose = new Matrix3x2f(g.pose());
        ScreenRectangle scissor = g.scissorStack.peek();
        ScreenRectangle b = bounds(x0, y0, x1, y1, pose, scissor);
        if (b == null) return;
        var view = Minecraft.getInstance().getTextureManager().getTexture(Pipelines.id(texture)).getTextureView();
        var setup = TextureSetup.singleTexture(view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        g.guiRenderState.addGuiElement(new QuadsState(pipeline, setup, pose, q, n, color, scissor, b));
    }

    /** Text vertically centred on cy. */
    public void text(String s, float x, float cy, float size, int color, boolean bold) {
        if (s.isEmpty() || (fade(color) >>> 24) < 3) return;
        VelixFont font = bold ? VelixFont.BOLD : VelixFont.REGULAR;
        float unit = size * k / 42f;
        float pen = px(x), baseline = py(cy) + 15f * unit;
        float start = pen, top = baseline - 48 * unit, cellPx = 64 * unit;
        float[] q = new float[s.length() * 8];
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            int c = font.glyph(s.charAt(i));
            if (c != ' ') {
                int index = font.cell[c] - 1;
                float u = (index % 16) / 16f, v = (index / 16) / 16f;
                int o = n++ * 8;
                q[o] = pen - 8 * unit;
                q[o + 1] = top;
                q[o + 2] = q[o] + cellPx;
                q[o + 3] = top + cellPx;
                q[o + 4] = u;
                q[o + 5] = v;
                q[o + 6] = u + 1 / 16f;
                q[o + 7] = v + 1 / 16f;
            }
            pen += font.advance[c] * unit;
        }
        if (n > 0) quads(Pipelines.SDF, font.texture, q, n, fade(color), start - 8 * unit, top, pen + 14 * unit, top + cellPx);
    }

    public void center(String s, float cx, float cy, float size, int color, boolean bold) {
        text(s, cx - width(s, size, bold) / 2, cy, size, color, bold);
    }

    public void image(String name, float x, float y, float w, float h, int color) {
        float x0 = px(x), y0 = py(y), x1 = px(x + w), y1 = py(y + h);
        quads(Pipelines.IMAGE, "textures/" + name + ".png", new float[]{x0, y0, x1, y1, 0, 0, 1, 1}, 1, fade(color),
                x0, y0, x1, y1);
    }

    public void clip(float x, float y, float w, float h) {
        g.enableScissor(Math.round(px(x)), Math.round(py(y)), Math.round(px(x + w)), Math.round(py(y + h)));
    }

    public void unclip() { g.disableScissor(); }

    /** Frame-rate independent smoothing. */
    public static float approach(float v, float target, float dt, float speed) {
        float next = v + (target - v) * (1f - (float) Math.exp(-speed * dt));
        return Math.abs(target - next) < 0.001f ? target : next;
    }
}
