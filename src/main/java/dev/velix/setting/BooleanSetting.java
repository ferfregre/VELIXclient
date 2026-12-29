package dev.velix.setting;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean value) { super(name, value); }
    @Override public void set(Boolean value) { this.value = Boolean.TRUE.equals(value); }
    public void toggle() { value = !value; }
}
