package com.kwamix.vantage.ui;

/** A value that eases toward a target over time. Frame-rate independent. */
public final class Anim {
    private double value;
    private long last = System.nanoTime();
    private final double speed;

    public Anim(double initial, double speed) {
        this.value = initial;
        this.speed = speed;
    }

    public double update(double target) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1e9);
        last = now;
        value += (target - value) * (1 - Math.exp(-speed * dt));
        if (Math.abs(target - value) < 0.001) value = target;
        return value;
    }

    public double get() { return value; }
    public void set(double v) { value = v; }
}
