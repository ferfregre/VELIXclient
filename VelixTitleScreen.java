package dev.velix.ui;

import dev.velix.render.Draw;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public class VelixTitleScreen extends VelixScreen {
    public VelixTitleScreen() { super("VELIX Client"); }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    void content(float mx, float my) {
        d.image("logo", W / 2 - 60, 18, 120, 64, -1);
        d.image("wordmark", W / 2 - 75, 92, 150, 17, -1);
        float x = W / 2 - 110;
        button("Одиночная игра", x, 136, 220, 32, mx, my, () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        button("Сетевая игра", x, 176, 220, 32, mx, my, () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
        button("AltManager", x, 216, 220, 32, mx, my, () -> minecraft.gui.setScreen(new AltManagerScreen(this)));
        button("Настройки", x, 264, 106, 30, mx, my, () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)));
        button("Выход", x + 114, 264, 106, 30, mx, my, () -> minecraft.stop());
        d.center("Аккаунт: " + minecraft.getUser().getName(), W / 2, 320, 10, Draw.MUTED, false);
        d.text("VELIX Client 1.1  •  Minecraft 26.3", 6, H - 8, 8, Draw.MUTED, false);
    }
}
