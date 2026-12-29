package dev.velix.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    private final String name;
    private boolean enabled;
    private final List<Object> settings = new ArrayList<>();

    protected Module(String name) { this.name = name; }
    public final String getName() { return name; }
    public final boolean isEnabled() { return enabled; }
    public final List<Object> getSettings() { return Collections.unmodifiableList(settings); }
    protected final <T> T addSetting(T setting) { settings.add(setting); return setting; }
    public final void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }
    public final void toggle() { setEnabled(!enabled); }
    protected void onEnable() {}
    protected void onDisable() {}
    public void tick() {}
}
