package com.velix.setting;

public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean v) { super(name, v); }
    public void toggle() { value = !value; }
}
