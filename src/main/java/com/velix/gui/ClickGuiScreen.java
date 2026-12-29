package com.velix.gui;

import com.velix.module.Module;
import com.velix.module.ModuleManager;
import com.velix.setting.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {
    public ClickGuiScreen() { super(Text.literal("Velix")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int y = 20;
        for (Module m : ModuleManager.getModules()) {
            ctx.drawTextWithShadow(textRenderer,
                    (m.enabled ? "§a● " : "§c○ ") + m.name, 20, y, 0xFFFFFF);
            y += 14;
            if (m.enabled) {
                for (Setting<?> s : m.settings) {
                    ctx.drawTextWithShadow(textRenderer,
                            " §7" + s.name + ": §f" + s.value, 32, y, 0xAAAAAA);
                    y += 12;
                }
            }
            y += 4;
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int y = 20;
        for (Module m : ModuleManager.getModules()) {
            if (my >= y && my < y + 14 && mx >= 20 && mx < 200) {
                m.toggle();
                return true;
            }
            y += 14;
            if (m.enabled) y += m.settings.size() * 12 + 4;
            y += 4;
        }
        return false;
    }

    @Override public boolean shouldPause() { return false; }
}
