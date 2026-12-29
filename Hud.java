package dev.velix.ui;

import dev.velix.render.Draw;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Watermark, list of toggled modules, coordinates and speed in the menu style. */
public final class Hud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final Map<Module, Float> SLIDE = new HashMap<>();
    private static final List<Module> VISIBLE = new ArrayList<>();
    private static long last = System.nanoTime(), refreshed;
    private static String info = "", coords = "", speed = "", facing = "";

    public static void render(GuiGraphicsExtractor g, DeltaTracker tracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        if (now - refreshed > 100_000_000L) { // text is rebuilt 10 times a second, not every frame
            refreshed = now;
            var p = mc.player;
            var entry = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
            info = mc.getFps() + " fps   •   " + (entry == null ? 0 : entry.getLatency()) + " ms   •   " + LocalTime.now().format(CLOCK);
            coords = (int) Math.floor(p.getX()) + "  " + (int) Math.floor(p.getY()) + "  " + (int) Math.floor(p.getZ());
            double dx = p.getX() - p.xo, dz = p.getZ() - p.zo;
            speed = Math.round(Math.sqrt(dx * dx + dz * dz) * 200) / 10.0 + " б/с";
            String[] sides = {"Юг", "Запад", "Север", "Восток"};
            facing = sides[Math.floorMod(Math.round(p.getYRot() / 90f), 4)];
        }

        Draw d = Draw.screen(g);
        d.begin();

        float nameW = d.width("VELIX", 11, true);
        float w = 44 + nameW + 14 + d.width(info, 8.5f, false) + 10;
        panel(d, 8, 8, w, 24);
        d.image("logo", 15, 13.5f, 25, 13.3f, -1);
        d.text("VELIX", 44, 20, 11, Draw.TEXT, true);
        d.rect(44 + nameW + 7, 13, 1, 14, 0, Draw.LINE);
        d.text(info, 44 + nameW + 14, 20, 8.5f, Draw.MUTED, false);

        VISIBLE.clear();
        for (List<Module> list : ClickGuiScreen.MODULES) {
            for (Module m : list) {
                float a = SLIDE.getOrDefault(m, 0f);
                a = Draw.approach(a, m.enabled ? 1 : 0, dt, 12);
                SLIDE.put(m, a);
                if (a > 0.01f) VISIBLE.add(m);
            }
        }
        float right = d.screenWidth() - 8, y = 8;
        for (Module m : VISIBLE) {
            float a = SLIDE.get(m);
            float mw = d.width(m.name, 9, true) + 20;
            float x = right - mw * a;
            d.alpha = a;
            panel(d, x, y, mw, 17);
            d.gradient(x + mw - 4, y + 4, 2, 9, 1, Draw.ACCENT2, Draw.ACCENT);
            d.text(m.name, x + 8, y + 8.5f, 9, Draw.TEXT, true);
            y += 20 * a;
        }
        d.alpha = 1;

        float bottom = d.screenHeight() - 40;
        float bw = Math.max(d.width(coords, 9.5f, true), d.width(speed + "   " + facing, 8.5f, false)) + 24;
        panel(d, 8, bottom, bw, 32);
        d.gradient(14, bottom + 7, 2.5f, 18, 1.2f, Draw.ACCENT, Draw.ACCENT2);
        d.text(coords, 21, bottom + 11, 9.5f, Draw.TEXT, true);
        d.text(speed + "   " + facing, 21, bottom + 23, 8.5f, Draw.MUTED, false);
        d.end();
    }

    private static void panel(Draw d, float x, float y, float w, float h) {
        d.glow(x, y, w, h, 7, 7, 0x40000000);
        d.rect(x - 0.7f, y - 0.7f, w + 1.4f, h + 1.4f, 7.7f, 0x90232734);
        d.rect(x, y, w, h, 7, 0xE60E1016);
    }
}
