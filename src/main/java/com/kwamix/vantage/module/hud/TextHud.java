package com.kwamix.vantage.module.hud;

import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.setting.BooleanSetting;
import com.kwamix.vantage.setting.ColorSetting;
import com.kwamix.vantage.ui.Theme;

/** A one-line HUD element: an optional label in the accent colour, then a value. */
public abstract class TextHud extends HudModule {
    protected final BooleanSetting showLabel = add(new BooleanSetting("show_label", "Show Label", true));
    protected final ColorSetting textColor = add(new ColorSetting("text_color", "Text Color", 0xFFFFFFFF));

    protected TextHud(String id, String name, String description, boolean enabledByDefault, double fx, double fy) {
        super(id, name, description, enabledByDefault, fx, fy);
    }

    /** The label, like "FPS". */
    protected abstract String label();

    /** The value. {@code editing} is true in the HUD editor, where a sample can be shown if there is no world. */
    protected abstract String value(boolean editing);

    private String labelText() { return showLabel.get() ? label() + ": " : ""; }

    @Override public int width() { return mc.font.width(labelText() + value(true)) + 10; }
    @Override public int height() { return mc.font.lineHeight + 7; }

    @Override
    protected void draw(HudGraphics g, int x, int y, boolean editing) {
        String l = labelText();
        int tx = x + 5, ty = y + 4;
        if (!l.isEmpty()) {
            g.text(l, tx, ty, Theme.accent(), textShadow.get());
            tx += g.textWidth(l);
        }
        g.text(value(editing), tx, ty, textColor.get(), textShadow.get());
    }

    protected boolean inWorld() { return mc.player != null && mc.level != null; }
}
