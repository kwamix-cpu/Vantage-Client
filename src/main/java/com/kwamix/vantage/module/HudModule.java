package com.kwamix.vantage.module;

import com.kwamix.vantage.platform.HudGraphics;

/** A module that draws something on screen at a movable position. */
public abstract class HudModule extends Module {
    private int x;
    private int y;

    protected HudModule(String id, String name, String description, boolean enabledByDefault, int x, int y) {
        super(id, name, description, Category.HUD, enabledByDefault);
        this.x = x;
        this.y = y;
    }

    /** Called every frame while enabled and the HUD is visible. */
    public abstract void render(HudGraphics g);

    /** Draws one line of text with the standard Vantage look. */
    protected void drawLabel(HudGraphics g, String text) {
        int w = g.textWidth(text);
        int h = g.lineHeight();
        g.fill(x - 2, y - 2, x + w + 2, y + h + 1, 0x80000000);
        g.text(text, x, y, 0xFFFFFFFF, true);
    }

    public int x() { return x; }
    public int y() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
