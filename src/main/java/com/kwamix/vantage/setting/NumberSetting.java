package com.kwamix.vantage.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String id, String name, double defaultValue, double min, double max, double step) {
        super(id, name, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    public void set(Double v) {
        double clamped = Math.max(min, Math.min(max, v));
        value = step > 0 ? Math.round(clamped / step) * step : clamped;
    }

    /** 0..1 position of the current value between min and max. */
    public double fraction() { return (value - min) / (max - min); }
    public void setFraction(double f) { set(min + f * (max - min)); }

    public String display() {
        return step >= 1 ? String.valueOf((long) Math.round(value)) : String.format("%.2f", value);
    }

    public double min() { return min; }
    public double max() { return max; }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement json) { set(json.getAsDouble()); }
}
