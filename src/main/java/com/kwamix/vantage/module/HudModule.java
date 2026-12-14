package com.kwamix.vantage.module;

import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.setting.BooleanSetting;
import com.kwamix.vantage.ui.Theme;

/**
 * A module that draws a box on the HUD. Its position is stored as a fraction of the
 * screen size, so it stays in the same place when the window is resized.
 * Subclasses report their size and draw their content; the HUD editor handles moving them.
 */
public abstract class HudModule extends Module {
    private double fx;
    private double fy;

    protected final BooleanSetting background = add(new BooleanSetting("background", "Background", true));
    protected final BooleanSetting textShadow = add(new BooleanSetting("text_shadow", "Text Shadow", true));

    protected HudModule(String id, String name, String description, boolean enabledByDefault, double fx, double fy) {
        super(id, name, description, Category.HUD, enabledByDefault);
        this.fx = fx;
        this.fy = fy;
    }

    /** True for elements that draw their own background (like Keystrokes), so the shared box is skipped. */
    protected boolean drawsOwnBackground() { return false; }

    /** Extra visibility rule on top of the on/off switch. */
    public boolean visible() { return true; }

    public abstract int width();
    public abstract int height();

    /** Draws the content with its top-left corner at (x, y). */
    protected abstract void draw(HudGraphics g, int x, int y, boolean editing);

    public final void render(HudGraphics g, int screenW, int screenH, boolean editing) {
        int x = x(screenW);
        int y = y(screenH);
        if (background.get() && !drawsOwnBackground()) g.rounded(x, y, x + width(), y + height(), 3, Theme.hudBackground());
        draw(g, x, y, editing);
    }

    /** Helper for single-line text elements with the standard padding. */
    protected void drawCenteredText(HudGraphics g, String text, int x, int y, int color) {
        int tx = x + (width() - g.textWidth(text)) / 2;
        int ty = y + (height() - g.lineHeight()) / 2 + 1;
        g.text(text, tx, ty, color, textShadow.get());
    }

    public int x(int screenW) { return (int) Math.round(fx * Math.max(1, screenW - width())); }
    public int y(int screenH) { return (int) Math.round(fy * Math.max(1, screenH - height())); }

    public void setPixelPosition(int x, int y, int screenW, int screenH) {
        fx = clamp01((double) x / Math.max(1, screenW - width()));
        fy = clamp01((double) y / Math.max(1, screenH - height()));
    }

    public double fx() { return fx; }
    public double fy() { return fy; }
    public void setFraction(double fx, double fy) { this.fx = clamp01(fx); this.fy = clamp01(fy); }

    private static double clamp01(double v) { return Math.max(0, Math.min(1, v)); }

    protected static ClientSettings client() { return VantageClient.settings(); }
}
