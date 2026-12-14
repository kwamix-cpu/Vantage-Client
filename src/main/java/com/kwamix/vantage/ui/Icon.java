package com.kwamix.vantage.ui;

import com.kwamix.vantage.platform.HudGraphics;

/** A picture from assets/vantage/textures/gui, drawn as one textured quad. */
public final class Icon {
    public static final Icon LOGO = new Icon("logo", 42, 48);
    public static final Icon COMBAT = new Icon("icon_combat", 22, 22);
    public static final Icon HUD = new Icon("icon_hud", 22, 22);
    public static final Icon PERFORMANCE = new Icon("icon_performance", 22, 22);
    public static final Icon KEYBINDS = new Icon("icon_keybinds", 22, 22);
    public static final Icon VISUALS = new Icon("icon_visuals", 22, 22);
    public static final Icon MODS = new Icon("icon_mods", 22, 22);
    public static final Icon PROFILES = new Icon("icon_profiles", 22, 22);
    public static final Icon SETTINGS = new Icon("icon_settings", 22, 22);
    public static final Icon SEARCH = new Icon("icon_search", 22, 22);

    private final String path;
    public final int width, height;

    private Icon(String name, int width, int height) {
        this.path = "textures/gui/" + name + ".png";
        this.width = width;
        this.height = height;
    }

    /** Draws in its own colours, {@code size} GUI pixels tall. */
    public void draw(HudGraphics g, int x, int y, int size) { draw(g, x, y, size, 0xFFFFFFFF); }

    /** Draws {@code size} GUI pixels tall, multiplied by an ARGB tint (icons are white, so this recolours them). */
    public void draw(HudGraphics g, int x, int y, int size, int tint) {
        g.image(path, x, y, widthFor(size), size, 0, 0, width, height, width, height, tint);
    }

    public int widthFor(int size) { return Math.round(width * size / (float) height); }
}
