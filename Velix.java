package dev.velix;

import com.mojang.blaze3d.platform.InputConstants;
import dev.velix.render.Pipelines;
import dev.velix.ui.ClickGuiScreen;
import dev.velix.ui.Hud;
import dev.velix.module.combat.KillAura;
import dev.velix.ui.VelixTitleScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.screens.TitleScreen;

public class Velix implements ClientModInitializer {
    public static KeyMapping openGui;

    @Override
    public void onInitializeClient() {
        Pipelines.init();
        KillAura.init();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("velix", "hud"), Hud::render);
        openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.velix.clickgui",
                InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.gui.screen() instanceof TitleScreen) mc.gui.setScreen(new VelixTitleScreen());
            while (openGui.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new ClickGuiScreen());
            }
        });
    }
}
