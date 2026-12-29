package dev.velix.ui;

import dev.velix.render.Draw;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Shared animated background and buttons for the menu screens. */
abstract class VelixScreen extends Screen {
    static final float W = 640, H = 400;
    private record Hit(float x, float y, float w, float h, Runnable action) {}
    private final List<Hit> hits = new ArrayList<>();
    private final long born = System.nanoTime();
    Draw d;

    VelixScreen(String title) { super(Component.literal(title)); }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Draw bg = Draw.screen(g);
        float w = bg.screenWidth(), h = bg.screenHeight();
        double t = (System.nanoTime() - born) / 1e9;
        bg.begin();
        bg.rect(-2, -2, w + 4, h + 4, 0, 0xFF050813);
        bg.glow(w / 2, h * 1.05f, 1, 1, 0.5f, h * 0.9f, 0x552052C8);
        for (int i = 0; i < 90; i++) {
            float x = (float) ((i * 137.5 + Math.sin(t * 0.4 + i) * 12) % w + w) % w;
            float y = h - (float) ((i * 53 + t * (5 + i % 7 * 2)) % h);
            int a = 40 + (int) (70 * (0.5 + 0.5 * Math.sin(t * 1.5 + i)));
            float size = i % 9 == 0 ? 2 : 1.2f;
            bg.rect(x, y, size, size, size / 2, (a << 24) | 0x6FC8FF);
        }
        bg.end();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        hits.clear();
        d = Draw.centred(g, W, H, 1, 0, 0);
        float in = Math.min(1f, (System.nanoTime() - born) / 4e8f);
        d.alpha = 1 - (1 - in) * (1 - in);
        d.begin();
        content(d.mx(mouseX), d.my(mouseY));
        d.end();
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    abstract void content(float mx, float my);

    void button(String label, float x, float y, float w, float h, float mx, float my, Runnable action) {
        boolean over = d.hover(mx, my, x, y, w, h);
        if (over) d.glow(x, y, w, h, 9, 9, 0x503D7BFF);
        d.rect(x - 1, y - 1, w + 2, h + 2, 10, over ? Draw.ACCENT : 0x55394668);
        d.rect(x, y, w, h, 9, over ? 0xF0182448 : 0xE00E1220);
        d.center(label, x + w / 2, y + h / 2, 11, over ? -1 : 0xFFC9D2EA, true);
        hits.add(new Hit(x, y, w, h, action));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        if (d != null && e.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            float mx = d.mx(e.x()), my = d.my(e.y());
            for (Hit b : hits) {
                if (d.hover(mx, my, b.x, b.y, b.w, b.h)) {
                    b.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(e, doubled);
    }
}
