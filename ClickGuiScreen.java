package dev.velix.ui;

import dev.velix.render.Draw;
import com.mojang.blaze3d.platform.InputConstants;
import dev.velix.Velix;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final float W = 680, H = 400, SIDE = 150, TOP = 40, CW = 249;
    private static final String[] TABS = {"Combat", "Visuals", "Player", "Settings"};
    private static final String[] ICONS = {"combat", "visuals", "player", "settings"};
    static final List<List<Module>> MODULES = new ArrayList<>();
    private static int tab;
    private static float dragX, dragY;

    static {
        for (String t : TABS) {
            List<Module> list = new ArrayList<>();
            for (int i = 1; i <= 8; i++) list.add(new Module(t.equals("Combat") && i == 1 ? "KillAura" : "Тестовый модуль " + i));
            list.get(0).open = true;
            MODULES.add(list);
        }
    }

    private static final String[] PERCENT = java.util.stream.IntStream.rangeClosed(0, 100)
            .mapToObj(i -> i + "%").toArray(String[]::new);

    private Draw d;
    private float openAnim, scroll, scrollTarget, maxScroll, tabAnim = tab, contentAnim;
    private long last = System.nanoTime();
    private boolean moving;
    private Module sliding;
    private int slider;
    private float slideX;
    private double grabX, grabY;

    public ClickGuiScreen() { super(Component.literal("VELIX ClickGUI")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Draw bg = Draw.screen(g);
        bg.begin();
        bg.rect(-2, -2, bg.screenWidth() + 4, bg.screenHeight() + 4, 0, (Math.round(130 * openAnim) << 24) | 0x05070D);
        bg.end();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        openAnim = Draw.approach(openAnim, 1, dt, 14);
        contentAnim = Draw.approach(contentAnim, 1, dt, 12);
        tabAnim = Draw.approach(tabAnim, tab, dt, 18);
        scroll = Draw.approach(scroll, scrollTarget, dt, 18);

        d = Draw.centred(g, W, H, 0.92f + 0.08f * openAnim, dragX, dragY);
        d.alpha = openAnim;
        float mx = d.mx(mouseX), my = d.my(mouseY);
        d.begin();

        d.glow(0, 0, W, H, 12, 22, 0x70000000);
        d.rect(-1, -1, W + 2, H + 2, 13, Draw.LINE);
        d.rect(0, 0, W, H, 12, Draw.PANEL);
        d.rect(SIDE, 8, 1, H - 16, 0, Draw.LINE);

        d.image("logo", 18, 14, 34, 18, -1);
        d.text("VELIX", 60, 20, 13, Draw.TEXT, true);
        d.text("Client", 60, 31, 8, Draw.MUTED, false);
        d.rect(12, 46, SIDE - 24, 24, 7, Draw.CARD);
        d.text(minecraft.getUser().getName(), 22, 58, 9, Draw.TEXT, false);

        d.rect(10, 88 + tabAnim * 34, SIDE - 20, 28, 8, 0xFF1B2133);
        d.rect(10, 95 + tabAnim * 34, 3, 14, 1.5f, Draw.ACCENT);
        for (int i = 0; i < TABS.length; i++) {
            float y = 88 + i * 34;
            int c = i == tab ? Draw.TEXT : d.hover(mx, my, 10, y, SIDE - 20, 28) ? 0xFFC3CAE0 : Draw.MUTED;
            d.image(ICONS[i], 32, 32, 22, y + 8, 12, 12, i == tab ? Draw.ACCENT2 : c);
            d.text(TABS[i], 42, y + 14, 10, c, i == tab);
        }
        d.text("Right Shift — закрыть", 16, H - 18, 8, Draw.MUTED, false);

        d.text(TABS[tab] + "  /  тестовый интерфейс", SIDE + 16, 20, 10, Draw.MUTED, false);
        d.rect(W - 104, 9, 92, 22, 7, d.hover(mx, my, W - 104, 9, 92, 22) ? 0xFF222738 : Draw.CARD);
        d.center("Свернуть всё", W - 58, 20, 9, Draw.TEXT, false);
        d.rect(SIDE + 1, TOP, W - SIDE - 1, 1, 0, Draw.LINE);

        d.clip(SIDE + 1, TOP + 1, W - SIDE - 2, H - TOP - 6);
        float col0 = 0, col1 = 0;
        List<Module> list = MODULES.get(tab);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int c = i % 2;
            float x = SIDE + 11 + c * (CW + 10);
            float y = TOP + 10 + (c == 0 ? col0 : col1) - scroll + (1 - contentAnim) * 14;
            m.enabledAnim = Draw.approach(m.enabledAnim, m.enabled ? 1 : 0, dt, 16);
            m.openAnim = Draw.approach(m.openAnim, m.open ? 1 : 0, dt, 16);
            float h = 44 + 138 * m.openAnim;
            if (y < H && y + h > TOP) card(m, x, y, h, dt); // off-screen cards are skipped
            if (c == 0) col0 += h + 9;
            else col1 += h + 9;
        }
        d.unclip();
        maxScroll = Math.max(0, Math.max(col0, col1) + 10 - (H - TOP));
        scrollTarget = Math.min(scrollTarget, maxScroll);
        d.end();
    }

    private void card(Module m, float x, float y, float h, float dt) {
        d.rect(x, y, CW, h, 9, Draw.CARD);
        d.text(m.name, x + 12, y + 16, 10, Draw.TEXT, true);
        d.text(m.name.equals("KillAura") ? "Автоматическая атака цели" : "Пустышка без функции", x + 12, y + 30, 8, Draw.MUTED, false);
        if (m.enabledAnim > 0) d.glow(x + CW - 56, y + 15, 26, 14, 7, 6, Draw.mix(0x003D7BFF, 0x603D7BFF, m.enabledAnim));
        d.rect(x + CW - 56, y + 15, 26, 14, 7, Draw.mix(0xFF2A2F3D, Draw.ACCENT, m.enabledAnim));
        d.rect(x + CW - 54 + 12 * m.enabledAnim, y + 17, 10, 10, 5, -1);
        d.text(m.open ? "–" : "+", x + CW - 19, y + 22, 13, Draw.MUTED, false);
        if (m.openAnim < 0.02f) return;

        // Contents are revealed as the card grows.
        float limit = y + h;
        String[] names = m.name.equals("KillAura") ? new String[]{"Дистанция", "Задержка атаки"} : new String[]{"Тестовый ползунок 1", "Тестовый ползунок 2"};
        for (int i = 0; i < 2; i++) {
            float sy = y + 52 + i * 38;
            if (m.name.equals("KillAura")) { double actual = i == 0 ? dev.velix.module.combat.KillAura.getRange() : dev.velix.module.combat.KillAura.getAttackDelayMs(); m.values[i] = (float) (i == 0 ? (actual - 2.0) / 4.0 : (actual - 100.0) / 900.0); }
            m.shown[i] = Draw.approach(m.shown[i], m.values[i], dt, 22);
            if (sy + 24 > limit) return;
            d.text(names[i], x + 12, sy, 9, Draw.TEXT, false);
            String value = m.name.equals("KillAura") ? (i == 0 ? String.format(java.util.Locale.ROOT, "%.1f", 2.0 + m.values[i] * 4.0) + "m" : Math.round(100 + m.values[i] * 900) + "ms") : PERCENT[Math.round(m.values[i] * 100)];
            d.text(value, x + CW - 12 - d.width(value, 9, true), sy, 9, Draw.ACCENT2, true);
            float tw = CW - 24;
            d.rect(x + 12, sy + 15, tw, 4, 2, 0xFF2A2F3D);
            d.gradient(x + 12, sy + 15, tw * m.shown[i], 4, 2, Draw.ACCENT, Draw.ACCENT2);
            d.rect(x + 7 + tw * m.shown[i], sy + 12, 10, 10, 5, -1);
        }
        float ry = y + 140;
        if (ry + 24 > limit) return;
        d.text("Режим (тест)", x + 12, ry + 12, 9, Draw.TEXT, false);
        d.rect(x + CW - 100, ry + 1, 88, 22, 6, 0xFF222738);
        d.center(Module.MODES[m.mode] + "  ›", x + CW - 56, ry + 12, 9, Draw.TEXT, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        if (d == null) return false;
        float mx = d.mx(e.x()), my = d.my(e.y());
        boolean left = e.button() == InputConstants.MOUSE_BUTTON_LEFT;
        boolean right = e.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        if (left && d.hover(mx, my, W - 104, 9, 92, 22)) {
            MODULES.get(tab).forEach(m -> m.open = false);
            return true;
        }
        if (left && d.hover(mx, my, 0, 0, W, TOP)) {
            moving = true;
            grabX = e.x();
            grabY = e.y();
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            if (left && d.hover(mx, my, 10, 88 + i * 34, SIDE - 20, 28) && tab != i) {
                tab = i;
                scroll = scrollTarget = contentAnim = 0;
                return true;
            }
        }
        if (!d.hover(mx, my, SIDE, TOP, W - SIDE, H - TOP)) return false;
        float[] col = {0, 0};
        List<Module> list = MODULES.get(tab);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int c = i % 2;
            float x = SIDE + 11 + c * (CW + 10), y = TOP + 10 + col[c] - scroll;
            float h = 44 + 138 * m.openAnim;
            col[c] += h + 9;
            if (!d.hover(mx, my, x, y, CW, h)) continue;
            if (my < y + 44) {
                if (right || mx > x + CW - 26) m.open = !m.open;
                else if (left) {
                    m.enabled = !m.enabled;
                    if (m.name.equals("KillAura")) dev.velix.module.combat.KillAura.setEnabled(m.enabled);
                }
            } else if (left && m.open) {
                for (int s = 0; s < 2; s++) {
                    if (d.hover(mx, my, x + 6, y + 60 + s * 38, CW - 12, 16)) {
                        sliding = m;
                        slider = s;
                        slideX = x + 12;
                        slide(mx);
                    }
                }
                if (d.hover(mx, my, x + CW - 100, y + 141, 88, 22)) m.mode = (m.mode + 1) % Module.MODES.length;
            }
            return true;
        }
        return true;
    }

    private void slide(float mx) {
        sliding.values[slider] = Math.clamp((mx - slideX) / (CW - 24), 0f, 1f);
        if (sliding.name.equals("KillAura")) { if (slider == 0) dev.velix.module.combat.KillAura.setRange(2.0 + sliding.values[slider] * 4.0); else dev.velix.module.combat.KillAura.setAttackDelayMs(Math.round(100 + sliding.values[slider] * 900)); }
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (sliding != null) slide(d.mx(e.x()));
        if (moving) {
            float gs = (float) minecraft.getWindow().getGuiScale();
            dragX += (float) (e.x() - grabX) * gs;
            dragY += (float) (e.y() - grabY) * gs;
            grabX = e.x();
            grabY = e.y();
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        moving = false;
        sliding = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scrollTarget = Math.clamp(scrollTarget - (float) sy * 36, 0f, maxScroll);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (Velix.openGui.matches(e)) {
            onClose();
            return true;
        }
        return super.keyPressed(e);
    }
}
