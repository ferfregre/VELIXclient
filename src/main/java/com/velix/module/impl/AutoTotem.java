package com.velix.module.impl;

import com.velix.module.Module;
import com.velix.setting.BooleanSetting;
import com.velix.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    public final NumberSetting maxHp = new NumberSetting("Max HP", 16f, 1f, 20f, 0.5f);
    public final NumberSetting swapDelay = new NumberSetting("Swap Delay", 100f, 0f, 500f, 10f);

    private long lastTry = 0;

    public AutoTotem() {
        super("AutoTotem");
        addSetting(maxHp);
        addSetting(swapDelay);
    }

    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (p.playerScreenHandler != p.currentScreenHandler) return; // открыт контейнер
        if (p.getHealth() > maxHp.value) return;
        if (p.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) return;

        long now = System.currentTimeMillis();
        if (now - lastTry < swapDelay.value) return;

        int slot = findTotem(p);
        if (slot < 0) return; // тотема нет — ждём

        mc.interactionManager.clickSlot(
                p.playerScreenHandler.syncId,
                slot, 40, SlotActionType.SWAP, p);
        lastTry = now;
    }

    private int findTotem(ClientPlayerEntity p) {
        for (int i = 9; i <= 44; i++) {
            if (p.playerScreenHandler.getSlot(i).getStack().getItem() == Items.TOTEM_OF_UNDYING)
                return i;
        }
        return -1;
    }
}
