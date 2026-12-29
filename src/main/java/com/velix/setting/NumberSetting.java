package com.velix.setting;

public class NumberSetting extends Setting<Float> {
    public final float min, max, step;
    public NumberSetting(String name, float v, float min, float max, float step) {
        super(name, v);
        this.min = min; this.max = max; this.step = step;
    }
    public void set(float v) {
        value = Math.max(min, Math.min(max, v));
    }
}
