package dev.hackclient;

/** A slider setting with a min, max and step. */
public class NumberSetting {
    public final String name;
    public final double min, max, step;
    private double value;

    public NumberSetting(String name, double min, double max, double def, double step) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.step = step;
        set(def);
    }

    public double get() { return value; }
    public float f() { return (float) value; }
    public int i() { return (int) Math.round(value); }

    public void set(double v) {
        v = Math.round((v - min) / step) * step + min;
        value = Math.max(min, Math.min(max, v));
    }

    public double ratio() { return (value - min) / (max - min); }

    public String display() {
        return step >= 1 ? String.valueOf(i()) : String.format(java.util.Locale.ROOT, "%.2f", value);
    }
}
