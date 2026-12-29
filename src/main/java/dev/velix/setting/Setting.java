package dev.velix.setting;

public abstract class Setting<T> {
    private final String name;
    protected T value;
    protected Setting(String name, T value) { this.name = name; this.value = value; }
    public final String getName() { return name; }
    public T get() { return value; }
    public abstract void set(T value);
}
