package com.kwamix.vantage.module.hud;

import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.setting.BooleanSetting;
import com.kwamix.vantage.ui.Anim;
import com.kwamix.vantage.ui.Theme;
import net.minecraft.client.KeyMapping;

import java.util.HashMap;
import java.util.Map;

/** W, A, S, D, mouse buttons and space, lighting up as you press them. */
public final class KeystrokesHud extends HudModule {
    private static final int KEY = 20, GAP = 2;
    private final BooleanSetting showMouse = add(new BooleanSetting("show_mouse", "Show Mouse Buttons", true));
    private final BooleanSetting showCps = add(new BooleanSetting("show_cps", "Show CPS on Mouse", true));
    private final BooleanSetting showSpace = add(new BooleanSetting("show_space", "Show Space Bar", true));
    private final Map<KeyMapping, Anim> anims = new HashMap<>();

    public KeystrokesHud() { super("keystrokes", "Keystrokes", "Shows the movement keys and mouse buttons you press.", true, 1.0, 0.0); }

    @Override protected boolean drawsOwnBackground() { return true; }

    @Override public int width() { return KEY * 3 + GAP * 2; }

    @Override public int height() {
        int h = KEY * 2 + GAP;
        if (showMouse.get()) h += GAP + KEY;
        if (showSpace.get()) h += GAP + 10;
        return h;
    }

    @Override
    protected void draw(HudGraphics g, int x, int y, boolean editing) {
        var o = mc.options;
        key(g, o.keyUp, x + KEY + GAP, y, KEY, KEY, null);
        int row = y + KEY + GAP;
        key(g, o.keyLeft, x, row, KEY, KEY, null);
        key(g, o.keyDown, x + KEY + GAP, row, KEY, KEY, null);
        key(g, o.keyRight, x + (KEY + GAP) * 2, row, KEY, KEY, null);
        row += KEY + GAP;
        if (showMouse.get()) {
            int half = (width() - GAP) / 2;
            key(g, o.keyAttack, x, row, half, KEY, showCps.get() ? Clicks.left() + " CPS" : "LMB");
            key(g, o.keyUse, x + half + GAP, row, width() - half - GAP, KEY, showCps.get() ? Clicks.right() + " CPS" : "RMB");
            row += KEY + GAP;
        }
        if (showSpace.get()) {
            double t = anim(o.keyJump).update(o.keyJump.isDown() ? 1 : 0);
            box(g, x, row, width(), 10, t);
            int lw = width() / 3;
            g.fill(x + (width() - lw) / 2, row + 4, x + (width() + lw) / 2, row + 5, Theme.blend(0xFFFFFFFF, 0xFF000000, t * 0.8));
        }
    }

    private void key(HudGraphics g, KeyMapping k, int x, int y, int w, int h, String label) {
        double t = anim(k).update(k.isDown() ? 1 : 0);
        box(g, x, y, w, h, t);
        String text = label != null ? label : k.getTranslatedKeyMessage().getString();
        if (text.length() > 3 && label == null) text = text.substring(0, 3);
        int color = Theme.blend(0xFFFFFFFF, 0xFF000000, t * 0.8);
        g.centeredText(text, x + w / 2, y + (h - 8) / 2 + 1, color, textShadow.get() && t < 0.5);
    }

    private void box(HudGraphics g, int x, int y, int w, int h, double t) {
        int idle = background.get() ? Theme.hudBackground() : 0;
        g.rounded(x, y, x + w, y + h, 3, Theme.blend(idle, Theme.withAlpha(0xFFFFFFFF, 0xE0), t));
    }

    private Anim anim(KeyMapping k) { return anims.computeIfAbsent(k, x -> new Anim(0, 20)); }
}
