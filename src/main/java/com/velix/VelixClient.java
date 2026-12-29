package com.velix;

import com.velix.gui.ClickGuiScreen;
import com.velix.module.ModuleManager;
import com.velix.module.impl.AutoTotem;
import com.velix.module.impl.KillAura;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VelixClient implements ClientModInitializer {

    public static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // 1. Регистрация модулей
        ModuleManager.register(new KillAura());
        ModuleManager.register(new AutoTotem());

        // 2. Тик-хук
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            ModuleManager.tickAll();
        });

        // 3. Клавиша открытия GUI (Right Shift)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.velix.gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.create(net.minecraft.util.Identifier.of("velix", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
        });
    }
}
