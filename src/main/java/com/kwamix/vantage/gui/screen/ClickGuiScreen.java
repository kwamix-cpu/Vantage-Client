package com.kwamix.vantage.gui.screen;

import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.gui.VScreen;
import com.kwamix.vantage.gui.widget.Switch;
import com.kwamix.vantage.gui.widget.VButton;
import com.kwamix.vantage.module.Category;
import com.kwamix.vantage.module.Module;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.platform.Screens;
import com.kwamix.vantage.setting.*;
import com.kwamix.vantage.ui.Anim;
import com.kwamix.vantage.ui.Theme;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The main Vantage menu: categories on the left, module cards on the right.
 * Clicking a card expands its settings. Layout is rebuilt every frame and click
 * targets are recorded as it draws, which keeps input and visuals in sync.
 */
public final class ClickGuiScreen extends VScreen {
    private static final int SIDEBAR = 112;
    private static final int CARD_H = 34;
    private static final int ROW_H = 20;
    private static final int SLIDER_ROW_H = 26;
    private static final int PAD = 10;

    private static Category selected = Category.HUD;

    private final Screen parent;
    private final Anim open = new Anim(0, 12);
    private final Anim scrollAnim = new Anim(0, 18);
    private final Map<Module, Switch> switches = new HashMap<>();
    private final Map<BooleanSetting, Switch> settingSwitches = new HashMap<>();
    private final Map<Category, Anim> categoryHover = new HashMap<>();
    private final Set<Module> expanded = new HashSet<>();
    private final List<Hit> hits = new ArrayList<>();

    private VButton editHud;
    private double scroll;
    private int contentHeight;
    private int wx, wy, ww, wh;

    private NumberSetting draggingSlider;
    private int sliderX, sliderW;

    private record Hit(int x, int y, int w, int h, ClickAction action) {}
    private interface ClickAction { void click(int button, double mx); }

    public ClickGuiScreen(Screen parent) {
        super("Vantage");
        this.parent = parent;
    }

    @Override
    protected void init() {
        ww = Math.min(480, width - 20);
        wh = Math.min(290, height - 20);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        editHud = new VButton("Edit HUD Layout", true, () -> Screens.open(new HudEditorScreen(this)))
                .bounds(wx + 8, wy + wh - 28, SIDEBAR - 16, 20);
    }

    @Override
    protected void draw(HudGraphics g, int mx, int my, float delta) {
        hits.clear();
        double t = open.update(1);
        g.fill(0, 0, width, height, Theme.withAlpha(Theme.overlay(), (int) ((Theme.overlay() >>> 24) * t)));

        int slide = (int) Math.round((1 - t) * 12);
        g.push(0, slide, 1);

        // window and sidebar
        g.rounded(wx - 1, wy - 1, wx + ww + 1, wy + wh + 1, 7, Theme.border());
        g.rounded(wx, wy, wx + ww, wy + wh, 6, Theme.window());
        g.rounded(wx, wy, wx + SIDEBAR, wy + wh, 6, Theme.sidebar());
        g.fill(wx + SIDEBAR - 6, wy, wx + SIDEBAR, wy + wh, Theme.sidebar());

        // logo
        g.scaledText("Vantage", wx + 12, wy + 12, 1.5f, Theme.accent(), false);
        g.text("Client v" + VantageClient.version(), wx + 12, wy + 28, Theme.subtext(), false);

        // categories
        int cy = wy + 48;
        for (Category c : Category.values()) {
            boolean active = c == selected;
            boolean hovered = inside(mx, my - slide, wx + 6, cy, SIDEBAR - 12, 18);
            double h = categoryHover.computeIfAbsent(c, k -> new Anim(0, 14)).update(active ? 1 : hovered ? 0.5 : 0);
            if (h > 0.01) g.rounded(wx + 6, cy, wx + SIDEBAR - 6, cy + 18, 4, Theme.withAlpha(Theme.accent(), (int) (0x40 * h)));
            if (active) g.fill(wx + 6, cy + 4, wx + 8, cy + 14, Theme.accent());
            g.text(c.displayName, wx + 14, cy + 5, active ? Theme.text() : Theme.subtext(), false);
            int count = VantageClient.modules().in(c).size();
            if (count > 0) g.text(String.valueOf(count), wx + SIDEBAR - 14 - g.textWidth(String.valueOf(count)), cy + 5, Theme.subtext(), false);
            final Category cat = c;
            hits.add(new Hit(wx + 6, cy, SIDEBAR - 12, 18, (b, x) -> { selected = cat; scroll = 0; }));
            cy += 20;
        }

        editHud.render(g, mx, my - slide);

        // content header
        int cx = wx + SIDEBAR + PAD;
        int cw = ww - SIDEBAR - PAD * 2;
        g.scaledText(selected.displayName, cx, wy + 12, 1.25f, Theme.text(), false);
        List<Module> modules = VantageClient.modules().in(selected);
        g.text(modules.size() + (modules.size() == 1 ? " module" : " modules"), cx, wy + 26, Theme.subtext(), false);

        // scrolling card list
        int listTop = wy + 42;
        int listBottom = wy + wh - PAD;
        double maxScroll = Math.max(0, contentHeight - (listBottom - listTop));
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        int offset = (int) Math.round(scrollAnim.update(scroll));

        g.scissor(cx, listTop, cx + cw, listBottom);
        int y = listTop - offset;
        if (modules.isEmpty()) {
            g.centeredText("Nothing here yet", cx + cw / 2, listTop + 40, Theme.subtext(), false);
            g.centeredText("Modules in this category will show up here.", cx + cw / 2, listTop + 54, Theme.subtext(), false);
        }
        for (Module m : modules) {
            y = drawCard(g, m, cx, y, cw, mx, my - slide, listTop, listBottom) + 6;
        }
        contentHeight = y + offset - listTop;
        g.endScissor();

        // scrollbar
        if (maxScroll > 0) {
            int trackH = listBottom - listTop;
            int barH = Math.max(20, trackH * trackH / contentHeight);
            int barY = listTop + (int) ((trackH - barH) * (offset / maxScroll));
            g.rounded(wx + ww - 5, barY, wx + ww - 3, barY + barH, 1, Theme.track());
        }

        g.pop();
    }

    private int drawCard(HudGraphics g, Module m, int x, int y, int w, int mx, int my, int clipTop, int clipBottom) {
        boolean open = expanded.contains(m) || m.isAlwaysOn();
        int settingsH = open ? settingsHeight(m) : 0;
        int h = CARD_H + settingsH;
        boolean hovered = inside(mx, my, x, y, w, CARD_H) && my >= clipTop && my < clipBottom;

        g.rounded(x, y, x + w, y + h, 5, hovered ? Theme.cardHover() : Theme.card());
        g.text(m.name(), x + 10, y + 8, Theme.text(), false);
        g.text(m.description(), x + 10, y + 20, Theme.subtext(), false);

        if (!m.isAlwaysOn()) {
            Switch sw = switches.computeIfAbsent(m, k -> new Switch(m.isEnabled()));
            sw.render(g, x + w - Switch.WIDTH - 10, y + (CARD_H - Switch.HEIGHT) / 2, m.isEnabled());
            if (!m.settings().isEmpty()) {
                g.text(open ? "-" : "+", x + w - Switch.WIDTH - 22, y + 13, Theme.subtext(), false);
            }
        }
        addClippedHit(x, y, w, CARD_H, clipTop, clipBottom, (b, cx) -> {
            boolean onSwitch = cx >= x + w - Switch.WIDTH - 14;
            if (b == 0 && onSwitch && !m.isAlwaysOn()) m.toggle();
            else if (!m.settings().isEmpty() && !m.isAlwaysOn()) {
                if (!expanded.remove(m)) expanded.add(m);
            } else if (b == 0 && !m.isAlwaysOn()) m.toggle();
        });

        if (open) {
            int sy = y + CARD_H;
            g.fill(x + 10, sy - 1, x + w - 10, sy, Theme.border());
            for (Setting<?> s : m.settings()) {
                sy = drawSetting(g, s, x + 10, sy + 2, w - 20, mx, my, clipTop, clipBottom);
            }
        }
        return y + h;
    }

    private int settingsHeight(Module m) {
        int h = 6;
        for (Setting<?> s : m.settings()) h += (s instanceof NumberSetting ? SLIDER_ROW_H : ROW_H) + 2;
        return h;
    }

    private int drawSetting(HudGraphics g, Setting<?> s, int x, int y, int w, int mx, int my, int clipTop, int clipBottom) {
        int textY = y + 6;
        g.text(s.name(), x, textY, Theme.text(), false);

        if (s instanceof BooleanSetting b) {
            Switch sw = settingSwitches.computeIfAbsent(b, k -> new Switch(b.get()));
            sw.render(g, x + w - Switch.WIDTH, y + 4, b.get());
            addClippedHit(x, y, w, ROW_H, clipTop, clipBottom, (btn, cx) -> b.toggle());
            return y + ROW_H;
        }
        if (s instanceof NumberSetting n) {
            String v = n.display();
            g.text(v, x + w - g.textWidth(v), textY, Theme.subtext(), false);
            int trackY = y + 19;
            g.rounded(x, trackY, x + w, trackY + 3, 1, Theme.track());
            int filled = (int) Math.round(w * n.fraction());
            g.rounded(x, trackY, x + filled, trackY + 3, 1, Theme.accent());
            g.rounded(x + filled - 3, trackY - 2, x + filled + 4, trackY + 5, 3, 0xFFFFFFFF);
            addClippedHit(x, y, w, SLIDER_ROW_H, clipTop, clipBottom, (btn, cx) -> {
                draggingSlider = n;
                sliderX = x;
                sliderW = w;
                n.setFraction((cx - x) / w);
            });
            return y + SLIDER_ROW_H;
        }
        if (s instanceof ModeSetting mode) {
            String v = "< " + mode.get() + " >";
            g.text(v, x + w - g.textWidth(v), textY, Theme.accent(), false);
            addClippedHit(x, y, w, ROW_H, clipTop, clipBottom, (btn, cx) -> mode.cycle(btn == 1 ? -1 : 1));
            return y + ROW_H;
        }
        if (s instanceof ColorSetting c) {
            g.rounded(x + w - 24, y + 4, x + w, y + 16, 3, Theme.border());
            g.rounded(x + w - 23, y + 5, x + w - 1, y + 15, 3, c.get());
            addClippedHit(x, y, w, ROW_H, clipTop, clipBottom, (btn, cx) -> c.cycle(btn == 1 ? -1 : 1));
            return y + ROW_H;
        }
        return y + ROW_H;
    }

    private void addClippedHit(int x, int y, int w, int h, int clipTop, int clipBottom, ClickAction action) {
        int top = Math.max(y, clipTop);
        int bottom = Math.min(y + h, clipBottom);
        if (bottom > top) hits.add(new Hit(x, top, w, bottom - top, action));
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        double slide = (1 - open.get()) * 12;
        double y = my - slide;
        if (editHud.click(mx, y, button)) return true;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (inside(mx, y, h.x, h.y, h.w, h.h)) {
                h.action.click(button, mx);
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean onDrag(double mx, double my, int button, double dx, double dy) {
        if (draggingSlider != null) {
            draggingSlider.setFraction((mx - sliderX) / sliderW);
            return true;
        }
        return false;
    }

    @Override
    protected boolean onRelease(double mx, double my, int button) {
        draggingSlider = null;
        return false;
    }

    @Override
    protected boolean onScroll(double mx, double my, double amount) {
        scroll -= amount * 24;
        return true;
    }

    @Override
    public void onClose() {
        VantageClient.config().save();
        Screens.open(parent);
    }
}
