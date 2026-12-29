package com.velix.module;

import com.velix.setting.Setting;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public boolean enabled = false;
    public final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name) { this.name = name; }

    public void onEnable() {}
    public void onDisable() {}
    public void tick() {}

    public <T extends Setting<?>> T addSetting(T s) {
        settings.add(s);
        return s;
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
    }
}
