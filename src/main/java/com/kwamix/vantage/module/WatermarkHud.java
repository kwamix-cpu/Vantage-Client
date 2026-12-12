package com.kwamix.vantage.module;

import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.ui.Theme;

/** The "Vantage" logo in the corner of the HUD. Part of the client's look, not a gameplay module. */
public final class WatermarkHud extends HudModule {
    private static final String TEXT = "Vantage";

    public WatermarkHud() {
        super("watermark", "Watermark", "Shows the Vantage logo on screen.", true, 0.0, 0.0);
    }

    @Override public int width() { return 6 + mc.font.width(TEXT) + 8; }
    @Override public int height() { return mc.font.lineHeight + 8; }

    @Override
    public boolean visible() { return client().watermark.get(); }

    @Override
    protected void draw(HudGraphics g, int x, int y, boolean editing) {
        g.fill(x, y, x + 2, y + height(), Theme.accent());
        g.text(TEXT, x + 7, y + 5, Theme.accent(), textShadow.get());
    }
}
