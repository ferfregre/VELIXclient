package dev.velix.render;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Metrics for the SDF atlases: 64px cells, 16 per row, 42px em, pen at (8, 48). */
final class VelixFont {
    static final VelixFont REGULAR = new VelixFont("ui"), BOLD = new VelixFont("bold");
    final String texture;
    final int[] cell = new int[0x2100];
    final float[] advance = new float[0x2100];

    private VelixFont(String name) {
        texture = "atlas/" + name + ".png";
        try (InputStream in = VelixFont.class.getResourceAsStream("/assets/velix/atlas/" + name + ".txt")) {
            int index = 0;
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                int space = line.indexOf(' ');
                int code = Integer.parseInt(line.substring(0, space));
                cell[code] = ++index;
                advance[code] = Float.parseFloat(line.substring(space + 1).trim());
            }
        } catch (IOException e) {
            throw new IllegalStateException("VELIX font " + name, e);
        }
    }

    int glyph(char c) { return c < cell.length && cell[c] != 0 ? c : '?'; }

    float width(String s) {
        float w = 0;
        for (int i = 0; i < s.length(); i++) w += advance[glyph(s.charAt(i))];
        return w / 42f;
    }
}
