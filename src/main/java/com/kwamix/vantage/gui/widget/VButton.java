package com.kwamix.vantage.gui.widget;

import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.ui.Anim;
import com.kwamix.vantage.ui.Theme;

/** The Vantage button: rounded, with an animated accent highlight on hover. */
public final class VButton {
    public int x, y, width, height;
    private final String label;
    private final Runnable action;
    private final boolean primary;
    private final Anim hover = new Anim(0, 14);

    public VButton(String label, boolean primary, Runnable action) {
        this.label = label;
        this.primary = primary;
        this.action = action;
    }

    public VButton bounds(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
        return this;
    }

    public void render(HudGraphics g, int mouseX, int mouseY) {
        double h = hover.update(isHovered(mouseX, mouseY) ? 1 : 0);
        int base = primary ? Theme.accent() : Theme.card();
        int hot = primary ? Theme.blend(Theme.accent(), 0xFFFFFFFF, 0.2) : Theme.cardHover();
        g.rounded(x, y, x + width, y + height, 4, Theme.blend(base, hot, h));
        if (!primary) {
            int barW = (int) Math.round((width - 8) * h);
            if (barW > 0) g.fill(x + (width - barW) / 2, y + height - 2, x + (width + barW) / 2, y + height - 1, Theme.accent());
        }
        int textColor = primary ? 0xFFFFFFFF : Theme.text();
        g.centeredText(label, x + width / 2, y + (height - g.lineHeight()) / 2 + 1, textColor, false);
    }

    public boolean isHovered(double mx, double my) {
        return mx >= x && my >= y && mx < x + width && my < y + height;
    }

    public boolean click(double mx, double my, int button) {
        if (button == 0 && isHovered(mx, my)) {
            action.run();
            return true;
        }
        return false;
    }
}
