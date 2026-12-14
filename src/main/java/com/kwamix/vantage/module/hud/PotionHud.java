package com.kwamix.vantage.module.hud;

import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.setting.BooleanSetting;
import com.kwamix.vantage.ui.Theme;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;

/** Active potion effects with their level and time left. */
public final class PotionHud extends HudModule {
    private static final String[] ROMAN = {"", "", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X"};
    private final BooleanSetting showTime = add(new BooleanSetting("show_time", "Show Time Left", true));
    private final BooleanSetting blink = add(new BooleanSetting("blink", "Blink When Ending", true));

    public PotionHud() { super("potions", "Potion Effects", "Active effects with time left.", true, 1.0, 0.25); }

    private record Line(String name, String time, int color, boolean ending) {}

    private List<Line> lines(boolean editing) {
        List<Line> out = new ArrayList<>();
        if (mc.player == null) {
            if (editing) {
                out.add(new Line("Speed II", "1:30", 0xFF7CD5FF, false));
                out.add(new Line("Strength", "0:08", 0xFFFFC700, true));
            }
            return out;
        }
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            int amp = e.getAmplifier() + 1;
            String name = e.getEffect().value().getDisplayName().getString() + (amp < ROMAN.length ? ROMAN[amp] : " " + amp);
            String time;
            if (e.isInfiniteDuration()) time = "**:**";
            else {
                int secs = e.getDuration() / 20;
                time = secs / 60 + ":" + String.format("%02d", secs % 60);
            }
            int color = 0xFF000000 | e.getEffect().value().getColor();
            out.add(new Line(name, time, color, !e.isInfiniteDuration() && e.getDuration() < 200));
        }
        return out;
    }

    @Override public int width() {
        int w = 60;
        for (Line l : lines(true)) w = Math.max(w, mc.font.width(l.name) + (showTime.get() ? mc.font.width("  " + l.time) : 0));
        return w + 10;
    }

    @Override public int height() { return Math.max(1, lines(true).size()) * 11 + 6; }

    @Override
    protected void draw(HudGraphics g, int x, int y, boolean editing) {
        int yy = y + 4;
        boolean hidden = blink.get() && (System.currentTimeMillis() / 400) % 2 == 0;
        for (Line l : lines(editing)) {
            g.fill(x + 2, yy, x + 4, yy + 8, l.color);
            g.text(l.name, x + 7, yy, Theme.text(), textShadow.get());
            if (showTime.get() && !(l.ending && hidden)) {
                g.text(l.time, x + width() - 5 - g.textWidth(l.time), yy, Theme.subtext(), textShadow.get());
            }
            yy += 11;
        }
    }
}
