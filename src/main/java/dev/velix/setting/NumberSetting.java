package dev.velix.setting;

public final class NumberSetting extends Setting<Double> {
    private final double min, max, step;
    public NumberSetting(String name, double value, double min, double max, double step) {
        super(name, Math.max(min, Math.min(max, value)));
        if (min > max || step <= 0) throw new IllegalArgumentException("Invalid number setting bounds");
        this.min = min; this.max = max; this.step = step;
    }
    @Override public void set(Double value) {
        if (value == null || !Double.isFinite(value)) return;
        this.value = Math.max(min, Math.min(max, value));
    }
    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }
}
