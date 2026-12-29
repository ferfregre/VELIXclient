package com.velix.setting;

public class ModeSetting extends Setting<String> {
    public final String[] modes;
    public ModeSetting(String name, String v, String[] modes) {
        super(name, v);
        this.modes = modes;
    }
    public void next() {
        int i = 0;
        for (int j = 0; j < modes.length; j++) if (modes[j].equals(value)) { i = j; break; }
        value = modes[(i + 1) % modes.length];
    }
}
