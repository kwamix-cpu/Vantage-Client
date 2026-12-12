package com.kwamix.vantage.gui.widget;

import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.ui.Anim;
import com.kwamix.vantage.ui.Theme;

/** Draws an animated on/off toggle. Stateless apart from its animation; the caller owns the value. */
public final class Switch {
    public static final int WIDTH = 22;
    public static final int HEIGHT = 12;
    private final Anim anim;

    public Switch(boolean initial) { anim = new Anim(initial ? 1 : 0, 16); }

    public void render(HudGraphics g, int x, int y, boolean on) {
        double t = anim.update(on ? 1 : 0);
        g.rounded(x, y, x + WIDTH, y + HEIGHT, HEIGHT / 2, Theme.blend(Theme.track(), Theme.accent(), t));
        int knob = HEIGHT - 4;
        int kx = x + 2 + (int) Math.round((WIDTH - knob - 4) * t);
        g.rounded(kx, y + 2, kx + knob, y + 2 + knob, knob / 2, 0xFFFFFFFF);
    }
}
