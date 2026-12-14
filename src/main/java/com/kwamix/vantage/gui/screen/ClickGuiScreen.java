package com.kwamix.vantage.gui.screen;

import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.gui.VScreen;
import com.kwamix.vantage.gui.widget.Switch;
import com.kwamix.vantage.module.Category;
import com.kwamix.vantage.module.Module;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.platform.Screens;
import com.kwamix.vantage.platform.Session;
import com.kwamix.vantage.setting.*;
import com.kwamix.vantage.ui.Anim;
import com.kwamix.vantage.ui.Icon;
import com.kwamix.vantage.ui.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The main Vantage menu, laid out like the design mockup:
 * <ul>
 *   <li>a sidebar with the logo, the sections and Settings pinned to the bottom;</li>
 *   <li>a top bar with search, the player chip, the connection pill and window buttons;</li>
 *   <li>a settings column for the selected module (hero card, then one card per setting);</li>
 *   <li>a configuration panel with every module of the section as a grid of tiles.</li>
 * </ul>
 * Layout is rebuilt every frame and click targets are recorded as it draws, which keeps input and
 * visuals in sync.
 */
public final class ClickGuiScreen extends VScreen {
    private static final int TOP = 34;
    private static final int PAD = 12;
    private static final int GAP = 4;
    private static final int NAV_H = 20;

    private static Category selected = Category.HUD;
    private static final Map<Category, Module> focused = new EnumMap<>(Category.class);
    private static boolean maximized;

    private final Screen parent;
    private final Anim open = new Anim(0, 12);
    private final Anim leftScrollAnim = new Anim(0, 18);
    private final Anim rightScrollAnim = new Anim(0, 18);
    private final Map<Object, Switch> switches = new HashMap<>();
    private final Map<Object, Anim> hovers = new HashMap<>();
    private final List<Hit> hits = new ArrayList<>();

    private double leftScroll, rightScroll;
    private int leftContent, rightContent;
    private int wx, wy, ww, wh, sidebar;
    private int columnSplit;

    private String query = "";
    private boolean searchFocused;
    private Module focusedSearchResult;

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
        layout();
    }

    private void layout() {
        int margin = maximized ? 4 : 10;
        ww = maximized ? width - margin * 2 : Math.min(640, width - margin * 2);
        wh = maximized ? height - margin * 2 : Math.min(360, height - margin * 2);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        sidebar = ww < 520 ? 110 : 138;
    }

    // ------------------------------------------------------------------ frame

    @Override
    protected void draw(HudGraphics g, int mx, int rawMy, float delta) {
        hits.clear();
        double t = open.update(1);
        g.fill(0, 0, width, height, Theme.withAlpha(Theme.overlay(), (int) ((Theme.overlay() >>> 24) * t)));

        int slide = (int) Math.round((1 - t) * 12);
        int my = rawMy - slide;
        g.push(0, slide, 1);

        // window shell
        g.rounded(wx - 1, wy - 1, wx + ww + 1, wy + wh + 1, 9, Theme.border());
        g.rounded(wx, wy, wx + ww, wy + wh, 8, Theme.window());
        g.rounded(wx, wy, wx + sidebar, wy + wh, 8, Theme.sidebar());
        g.fill(wx + sidebar - 8, wy, wx + sidebar, wy + wh, Theme.sidebar());
        g.fill(wx + sidebar, wy, wx + sidebar + 1, wy + wh, Theme.border());

        drawSidebar(g, mx, my);
        drawTopBar(g, mx, my);
        drawContent(g, mx, my);

        g.pop();
    }

    // ------------------------------------------------------------------ sidebar

    private void drawSidebar(HudGraphics g, int mx, int my) {
        // logo block
        int logoH = 24;
        Icon.LOGO.draw(g, wx + 10, wy + 10, logoH);
        int tx = wx + 12 + Icon.LOGO.widthFor(logoH) + 4;
        g.text(trim(g, "§lVANTAGE CLIENT", wx + sidebar - tx - 6), tx, wy + 13, Theme.text(), false);
        g.text("v" + VantageClient.version(), tx, wy + 24, Theme.accent(), false);

        int y = wy + 46;
        for (Category c : Category.values()) {
            if (c == Category.CLIENT) continue;
            drawNavItem(g, c, y, mx, my);
            y += NAV_H + 2;
        }
        drawNavItem(g, Category.CLIENT, wy + wh - NAV_H - 8, mx, my);
    }

    private void drawNavItem(HudGraphics g, Category c, int y, int mx, int my) {
        boolean active = c == selected && query.isEmpty();
        int x1 = wx + 6, x2 = wx + sidebar - 6;
        boolean hovered = inside(mx, my, x1, y, x2 - x1, NAV_H);
        double h = hover(c).update(active ? 1 : hovered ? 0.45 : 0);
        if (h > 0.01) g.rounded(x1, y, x2, y + NAV_H, 4, Theme.withAlpha(Theme.raised(), (int) (255 * h)));
        if (active) {
            g.fill(wx + 1, y + 2, wx + 3, y + NAV_H - 2, Theme.accent());
            g.fill(wx + 3, y + 3, wx + 5, y + NAV_H - 3, Theme.withAlpha(Theme.accent(), 0x40));
        }
        int iconColor = active ? Theme.accent() : Theme.blend(Theme.subtext(), Theme.text(), h * 0.6);
        c.icon.draw(g, x1 + 6, y + (NAV_H - 10) / 2, 10, iconColor);
        int textColor = active ? Theme.text() : Theme.blend(Theme.subtext(), Theme.text(), 0.35 + h * 0.4);
        g.text(trim(g, c.displayName, x2 - x1 - 26), x1 + 22, y + (NAV_H - 8) / 2, textColor, false);
        hits.add(new Hit(x1, y, x2 - x1, NAV_H, (b, x) -> {
            selected = c;
            query = "";
            searchFocused = false;
            leftScroll = rightScroll = 0;
        }));
    }

    // ------------------------------------------------------------------ top bar

    private void drawTopBar(HudGraphics g, int mx, int my) {
        int left = wx + sidebar + PAD;
        int right = wx + ww - 8;
        int y = wy + 8;
        int h = 18;

        // window buttons: minimise, maximise, close (right to left)
        int bx = right - 12;
        drawWindowButton(g, bx, y + 3, 2, mx, my, this::onClose);
        bx -= 16;
        drawWindowButton(g, bx, y + 3, 1, mx, my, () -> { maximized = !maximized; layout(); });
        bx -= 16;
        drawWindowButton(g, bx, y + 3, 0, mx, my, this::onClose);
        int cursor = bx - 10;

        // connection pill
        Session.Link link = Session.link();
        int ping = Session.ping();
        String state;
        int color;
        switch (link) {
            case MULTIPLAYER -> {
                String quality = ping < 0 ? "Stable" : ping < 90 ? "Stable" : ping < 180 ? "Fair" : "Unstable";
                state = "Connected • " + quality;
                color = ping < 90 ? Theme.good() : ping < 180 ? Theme.warn() : 0xFFEF4444;
            }
            case SINGLEPLAYER -> { state = "Singleplayer • Local"; color = Theme.good(); }
            default -> { state = "Offline • Main Menu"; color = Theme.subtext(); }
        }
        int pillW = g.textWidth(state) + 20;
        int pillX = cursor - pillW;
        boolean roomForPill = pillX > left + 150;
        if (roomForPill) {
            g.roundedOutline(pillX, y + 1, cursor, y + h - 1, 4, Theme.withAlpha(color, 0x70), Theme.blend(Theme.window(), color, 0.16));
            g.rounded(pillX + 6, y + 7, pillX + 10, y + 11, 2, color);
            g.text(state, pillX + 14, y + 5, Theme.blend(color, 0xFFFFFFFF, 0.25), false);
            cursor = pillX - 8;
        }

        // player chip
        String name = Session.name();
        String sub = (link == Session.Link.MULTIPLAYER && ping >= 0 ? ping + "ms" : link == Session.Link.SINGLEPLAYER ? "Local" : "Menu")
                + " • " + Session.fps() + " FPS";
        String ign = "IGN: " + name;
        int chipW = 26 + Math.max(g.textWidth(ign), g.textWidth(sub)) + 8;
        int chipX = cursor - chipW;
        if (roomForPill && chipX > left + 150) {
            g.roundedOutline(chipX, y - 3, cursor, y + h + 3, 5, Theme.border(), Theme.raised());
            g.roundedGradient(chipX + 4, y, chipX + 20, y + 16, 3, Theme.accent(), Theme.accent2());
            String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
            g.centeredText("§l" + initial, chipX + 12, y + 4, 0xFFFFFFFF, true);
            g.text(ign, chipX + 24, y, Theme.text(), false);
            g.text(sub, chipX + 24, y + 10, Theme.subtext(), false);
            cursor = chipX - 8;
        }

        // search box
        int sw = Math.min(170, cursor - left);
        boolean hovered = inside(mx, my, left, y, sw, h);
        int border = searchFocused ? Theme.accent() : hovered ? Theme.blend(Theme.border(), Theme.subtext(), 0.4) : Theme.border();
        g.roundedOutline(left, y, left + sw, y + h, 4, border, Theme.raised());
        Icon.SEARCH.draw(g, left + 6, y + 4, 10, Theme.subtext());
        int textX = left + 20;
        if (query.isEmpty() && !searchFocused) {
            g.text(trim(g, "Search mods and settings...", sw - 26), textX, y + 5, Theme.subtext(), false);
        } else {
            String shown = query;
            while (g.textWidth(shown) > sw - 28 && !shown.isEmpty()) shown = shown.substring(1);
            g.text(shown, textX, y + 5, Theme.text(), false);
            if (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0) {
                int cx = textX + g.textWidth(shown) + 1;
                g.fill(cx, y + 4, cx + 1, y + 14, Theme.accent());
            }
        }
        hits.add(new Hit(left, y, sw, h, (b, x) -> {
            searchFocused = true;
            if (b == 1) query = "";
        }));
    }

    /** kind: 0 minimise, 1 maximise, 2 close. */
    private void drawWindowButton(HudGraphics g, int x, int y, int kind, int mx, int my, Runnable action) {
        boolean hovered = inside(mx, my, x - 3, y - 3, 14, 14);
        double h = hover("window" + kind).update(hovered ? 1 : 0);
        if (h > 0.01) {
            int bg = kind == 2 ? 0xFFE5484D : Theme.raised();
            g.rounded(x - 3, y - 3, x + 11, y + 11, 3, Theme.withAlpha(bg, (int) (255 * h)));
        }
        int c = Theme.blend(Theme.subtext(), 0xFFFFFFFF, h);
        switch (kind) {
            case 0 -> g.fill(x + 1, y + 4, x + 8, y + 5, c);
            case 1 -> g.outline(x + 1, y, x + 8, y + 8, c);
            default -> {
                for (int i = 0; i < 8; i++) {
                    g.fill(x + i, y + i, x + i + 1, y + i + 1, c);
                    g.fill(x + 7 - i, y + i, x + 8 - i, y + i + 1, c);
                }
            }
        }
        hits.add(new Hit(x - 3, y - 3, 14, 14, (b, mx2) -> action.run()));
    }

    // ------------------------------------------------------------------ content

    private List<Module> visibleModules() {
        if (query.isEmpty()) return VantageClient.modules().in(selected);
        String q = query.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : VantageClient.modules().all()) {
            boolean match = m.name().toLowerCase(Locale.ROOT).contains(q)
                    || m.description().toLowerCase(Locale.ROOT).contains(q)
                    || m.category().displayName.toLowerCase(Locale.ROOT).contains(q);
            for (Setting<?> s : m.settings()) match |= s.name().toLowerCase(Locale.ROOT).contains(q);
            if (match) out.add(m);
        }
        return out;
    }

    private Module focusedModule(List<Module> modules) {
        Module f = query.isEmpty() ? focused.get(selected) : focusedSearchResult;
        if (f == null || !modules.contains(f)) f = modules.isEmpty() ? null : modules.get(0);
        return f;
    }

    private void focus(Module m) {
        if (query.isEmpty()) focused.put(selected, m);
        else focusedSearchResult = m;
        leftScroll = 0;
    }

    private void drawContent(HudGraphics g, int mx, int my) {
        int cx = wx + sidebar + PAD;
        int cw = ww - sidebar - PAD * 2;
        int top = wy + TOP + 8;
        int bottom = wy + wh - 10;
        int lw = (int) ((cw - PAD) * 0.5);
        int rx = cx + lw + PAD;
        int rw = cw - lw - PAD;
        columnSplit = rx - PAD / 2;

        List<Module> modules = visibleModules();
        Module module = focusedModule(modules);

        // ---- left column: settings of the focused module
        String heading;
        if (module == null) heading = query.isEmpty() ? selected.displayName : "No results";
        else heading = module.name().endsWith("Settings") ? module.name() : module.name() + " Settings";
        g.scaledText("§l" + trim(g, heading, (int) (lw / 1.15f)), cx, top, 1.15f, Theme.text(), false);

        int listTop = top + 16;
        double maxLeft = Math.max(0, leftContent - (bottom - listTop));
        leftScroll = clamp(leftScroll, 0, maxLeft);
        int offset = (int) Math.round(leftScrollAnim.update(leftScroll));
        g.scissor(cx - 2, listTop, cx + lw + 2, bottom);
        int y = listTop - offset;
        if (module == null) {
            y = drawEmpty(g, cx, y, lw, query.isEmpty() ? "Nothing here yet" : "No matches for \"" + query + "\"",
                    query.isEmpty() ? "Modules for this section will show up here." : "Try another word.");
        } else {
            y = drawModuleSettings(g, module, cx, y, lw, mx, my, listTop, bottom);
        }
        leftContent = y + offset - listTop;
        g.endScissor();
        drawScrollbar(g, cx + lw + 3, listTop, bottom, offset, maxLeft, leftContent);

        // ---- right column: module grid
        String rightHeading = query.isEmpty()
                ? (selected == Category.CLIENT ? "Client Configuration" : selected.displayName + " Configuration")
                : "Search Results";
        g.scaledText("§l" + trim(g, rightHeading, (int) (rw / 1.15f)), rx, top, 1.15f, Theme.text(), false);

        double maxRight = Math.max(0, rightContent - (bottom - listTop));
        rightScroll = clamp(rightScroll, 0, maxRight);
        int rOffset = (int) Math.round(rightScrollAnim.update(rightScroll));
        g.scissor(rx - 2, listTop, rx + rw + 2, bottom);
        int ry = drawModulePanel(g, modules, module, rx, listTop - rOffset, rw, mx, my, listTop, bottom);
        rightContent = ry + rOffset - listTop;
        g.endScissor();
        drawScrollbar(g, rx + rw + 3, listTop, bottom, rOffset, maxRight, rightContent);
    }

    private int drawEmpty(HudGraphics g, int x, int y, int w, String title, String sub) {
        g.roundedOutline(x, y, x + w, y + 50, 5, Theme.border(), Theme.card());
        g.centeredText(trim(g, title, w - 12), x + w / 2, y + 14, Theme.text(), false);
        g.centeredText(trim(g, sub, w - 12), x + w / 2, y + 28, Theme.subtext(), false);
        return y + 50;
    }

    // ---- settings column

    private int drawModuleSettings(HudGraphics g, Module m, int x, int y, int w, int mx, int my, int clipTop, int clipBottom) {
        // hero card: gradient border, module name, status badge
        int heroH = 28;
        boolean heroHover = inside(mx, my, x, y, w, heroH) && my >= clipTop && my < clipBottom;
        double hh = hover("hero").update(heroHover ? 1 : 0);
        g.roundedGradient(x, y, x + w, y + heroH, 6, Theme.accent(), Theme.accent2());
        g.roundedGradient(x + 1, y + 1, x + w - 1, y + heroH - 1, 5,
                Theme.blend(Theme.card(), Theme.accent(), 0.16 + hh * 0.06),
                Theme.blend(Theme.card(), Theme.accent2(), 0.20 + hh * 0.06));
        m.category().icon.draw(g, x + 9, y + 9, 10, Theme.accent());

        String badge = m.isAlwaysOn() ? "Always On" : m.isEnabled() ? "Active" : "Inactive";
        int badgeColor = m.isAlwaysOn() || m.isEnabled() ? Theme.accent() : Theme.subtext();
        int bw = g.textWidth(badge) + 18;
        int bx = x + w - bw - 7;
        g.roundedOutline(bx, y + 7, bx + bw, y + heroH - 7, 4, Theme.withAlpha(badgeColor, 0x80), Theme.withAlpha(Theme.window(), 0xC0));
        g.rounded(bx + 6, y + 12, bx + 10, y + 16, 2, badgeColor);
        g.text(badge, bx + 13, y + 10, Theme.text(), false);
        g.text("§l" + trim(g, m.name().toUpperCase(Locale.ROOT), bx - x - 30), x + 24, y + 10, Theme.text(), false);
        if (!m.isAlwaysOn()) addClippedHit(x, y, w, heroH, clipTop, clipBottom, (b, cx) -> m.toggle());
        y += heroH + GAP + 2;

        // master toggle
        if (!m.isAlwaysOn()) {
            int rh = 28;
            rowCard(g, m, x, y, w, rh, mx, my, clipTop, clipBottom);
            g.text(trim(g, m.name(), w - 50), x + 9, y + 6, Theme.text(), false);
            g.text(trim(g, m.description(), w - 50), x + 9, y + 17, Theme.subtext(), false);
            toggle(g, m, x + w - Switch.WIDTH - 9, y + (rh - Switch.HEIGHT) / 2, m.isEnabled());
            addClippedHit(x, y, w, rh, clipTop, clipBottom, (b, cx) -> m.toggle());
            y += rh + GAP;
        } else {
            g.text(trim(g, m.description(), w), x + 2, y + 1, Theme.subtext(), false);
            y += 13;
        }

        for (Setting<?> s : m.settings()) {
            y = drawSettingRow(g, s, x, y, w, mx, my, clipTop, clipBottom) + GAP;
        }
        return y;
    }

    private void rowCard(HudGraphics g, Object key, int x, int y, int w, int h, int mx, int my, int clipTop, int clipBottom) {
        boolean hovered = inside(mx, my, x, y, w, h) && my >= clipTop && my < clipBottom;
        double t = hover(key).update(hovered ? 1 : 0);
        g.roundedOutline(x, y, x + w, y + h, 5, Theme.border(), Theme.blend(Theme.card(), Theme.cardHover(), t));
    }

    private int drawSettingRow(HudGraphics g, Setting<?> s, int x, int y, int w, int mx, int my, int clipTop, int clipBottom) {
        int ix = x + 9, iw = w - 18;
        if (s instanceof BooleanSetting b) {
            int h = 22;
            rowCard(g, s, x, y, w, h, mx, my, clipTop, clipBottom);
            g.text(trim(g, s.name(), iw - Switch.WIDTH - 6), ix, y + 7, Theme.text(), false);
            toggle(g, b, x + w - Switch.WIDTH - 9, y + (h - Switch.HEIGHT) / 2, b.get());
            addClippedHit(x, y, w, h, clipTop, clipBottom, (btn, cx) -> b.toggle());
            return y + h;
        }
        if (s instanceof NumberSetting n) {
            int h = 30;
            rowCard(g, s, x, y, w, h, mx, my, clipTop, clipBottom);
            g.text(trim(g, s.name(), iw), ix, y + 6, Theme.text(), false);
            String v = n.min() == 0 && n.max() == 1 ? Math.round(n.get() * 100) + "%" : n.display();
            int vw = g.textWidth(v);
            g.text(v, x + w - 9 - vw, y + 17, Theme.text(), false);
            int tx = ix, tw = iw - vw - 10;
            int trackY = y + 20;
            g.rounded(tx, trackY, tx + tw, trackY + 3, 1, Theme.track());
            int filled = (int) Math.round(tw * n.fraction());
            if (filled > 0) g.roundedGradient(tx, trackY, tx + filled, trackY + 3, 1, Theme.accent(), Theme.blend(Theme.accent(), Theme.accent2(), 0.35));
            g.rounded(tx + filled - 4, trackY - 3, tx + filled + 5, trackY + 6, 4, Theme.withAlpha(Theme.accent(), 0x60));
            g.rounded(tx + filled - 3, trackY - 2, tx + filled + 4, trackY + 5, 3, 0xFFFFFFFF);
            addClippedHit(tx - 4, y + 13, tw + 8, h - 13, clipTop, clipBottom, (btn, cx) -> {
                draggingSlider = n;
                sliderX = tx;
                sliderW = tw;
                n.setFraction((cx - tx) / tw);
            });
            return y + h;
        }
        if (s instanceof ModeSetting mode) {
            int h = 22;
            rowCard(g, s, x, y, w, h, mx, my, clipTop, clipBottom);
            String v = mode.get();
            int dw = g.textWidth(v) + 20;
            int dx = x + w - 9 - dw;
            g.text(trim(g, s.name(), dx - ix - 6), ix, y + 7, Theme.text(), false);
            g.roundedOutline(dx, y + 3, dx + dw, y + h - 3, 3, Theme.border(), Theme.raised());
            g.text(v, dx + 6, y + 7, Theme.text(), false);
            chevron(g, dx + dw - 10, y + 10, Theme.subtext());
            addClippedHit(x, y, w, h, clipTop, clipBottom, (btn, cx) -> mode.cycle(btn == 1 ? -1 : 1));
            return y + h;
        }
        if (s instanceof ColorSetting c) {
            int h = 22;
            rowCard(g, s, x, y, w, h, mx, my, clipTop, clipBottom);
            int dw = 30;
            int dx = x + w - 9 - dw;
            g.text(trim(g, s.name(), dx - ix - 6), ix, y + 7, Theme.text(), false);
            g.roundedOutline(dx, y + 3, dx + dw, y + h - 3, 3, Theme.border(), Theme.raised());
            g.rounded(dx + 4, y + 6, dx + 15, y + h - 6, 2, c.get());
            chevron(g, dx + dw - 10, y + 10, Theme.subtext());
            addClippedHit(x, y, w, h, clipTop, clipBottom, (btn, cx) -> c.cycle(btn == 1 ? -1 : 1));
            return y + h;
        }
        return y;
    }

    // ---- module panel

    private int drawModulePanel(HudGraphics g, List<Module> modules, Module current, int x, int y, int w,
                                int mx, int my, int clipTop, int clipBottom) {
        int cols = w >= 230 ? 2 : 1;
        int tileH = 38;
        int inner = w - 16;
        int tileW = (inner - (cols - 1) * 6) / cols;
        int rows = Math.max(1, (modules.size() + cols - 1) / cols);
        int panelH = 26 + (modules.isEmpty() ? 44 : rows * (tileH + 6)) + 4;

        g.roundedOutline(x, y, x + w, y + panelH, 6, Theme.border(), Theme.withAlpha(Theme.card(), 0xC0));
        Icon.HUD.draw(g, x + 9, y + 9, 9, Theme.subtext());
        g.text("§l" + (query.isEmpty() ? "MODULES" : "MATCHES"), x + 22, y + 10, Theme.text(), false);

        if (selected == Category.HUD && query.isEmpty()) {
            String label = "Edit HUD Layout";
            int bw = g.textWidth(label) + 12;
            int bx = x + w - 8 - bw;
            boolean hovered = inside(mx, my, bx, y + 5, bw, 16) && my >= clipTop && my < clipBottom;
            double t = hover("editHud").update(hovered ? 1 : 0);
            g.roundedGradient(bx, y + 5, bx + bw, y + 21, 3,
                    Theme.blend(Theme.accent(), 0xFFFFFFFF, t * 0.15), Theme.blend(Theme.accent2(), 0xFFFFFFFF, t * 0.15));
            g.centeredText(label, bx + bw / 2, y + 9, 0xFFFFFFFF, false);
            addClippedHit(bx, y + 5, bw, 16, clipTop, clipBottom, (b, cx) -> Screens.open(new HudEditorScreen(this)));
        }

        int ty = y + 26;
        if (modules.isEmpty()) {
            g.centeredText(query.isEmpty() ? "No modules in this section yet" : "Nothing matches", x + w / 2, ty + 12, Theme.subtext(), false);
            g.centeredText(query.isEmpty() ? "They will appear here as they are added." : "Search covers names and settings.", x + w / 2, ty + 24, Theme.subtext(), false);
        }
        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int tx = x + 8 + (i % cols) * (tileW + 6);
            int tyy = ty + (i / cols) * (tileH + 6);
            if (tyy > clipBottom || tyy + tileH < clipTop) continue; // off screen: skip the draw
            drawTile(g, m, m == current, tx, tyy, tileW, tileH, mx, my, clipTop, clipBottom);
        }
        return y + panelH;
    }

    private void drawTile(HudGraphics g, Module m, boolean current, int x, int y, int w, int h,
                          int mx, int my, int clipTop, int clipBottom) {
        boolean hovered = inside(mx, my, x, y, w, h) && my >= clipTop && my < clipBottom;
        double t = hover("tile" + m.id()).update(hovered ? 1 : 0);
        int border = current ? Theme.accent() : Theme.blend(Theme.border(), Theme.subtext(), t * 0.3);
        g.roundedOutline(x, y, x + w, y + h, 5, border, Theme.blend(Theme.cardHover(), Theme.raised(), 0.5 + t * 0.5));
        int textW = w - 18 - (m.isAlwaysOn() ? 0 : Switch.WIDTH + 4);
        g.text(trim(g, m.name(), textW), x + 8, y + 8, Theme.text(), false);
        g.text(trim(g, m.description(), w - 16), x + 8, y + 22, Theme.subtext(), false);
        if (!m.isAlwaysOn()) toggle(g, m, x + w - Switch.WIDTH - 7, y + 6, m.isEnabled());
        addClippedHit(x, y, w, h, clipTop, clipBottom, (b, cx) -> {
            boolean onSwitch = !m.isAlwaysOn() && cx >= x + w - Switch.WIDTH - 10;
            if (onSwitch) m.toggle();
            else focus(m);
        });
    }

    // ------------------------------------------------------------------ helpers

    private void toggle(HudGraphics g, Object key, int x, int y, boolean on) {
        switches.computeIfAbsent(key, k -> new Switch(on)).render(g, x, y, on);
    }

    private Anim hover(Object key) {
        return hovers.computeIfAbsent(key, k -> new Anim(0, 14));
    }

    private static void chevron(HudGraphics g, int x, int y, int color) {
        for (int i = 0; i < 3; i++) g.fill(x + i, y + i, x + 5 - i, y + i + 1, color);
    }

    private void drawScrollbar(HudGraphics g, int x, int top, int bottom, int offset, double max, int content) {
        if (max <= 0 || content <= 0) return;
        int track = bottom - top;
        int bar = Math.max(16, track * track / content);
        int by = top + (int) ((track - bar) * (offset / max));
        g.rounded(x, by, x + 2, by + bar, 1, Theme.track());
    }

    private static String trim(HudGraphics g, String s, int max) {
        if (max <= 0) return "";
        if (g.textWidth(s) <= max) return s;
        String dots = "...";
        while (!s.isEmpty() && g.textWidth(s + dots) > max) s = s.substring(0, s.length() - 1);
        return s + dots;
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    private void addClippedHit(int x, int y, int w, int h, int clipTop, int clipBottom, ClickAction action) {
        int top = Math.max(y, clipTop);
        int bottom = Math.min(y + h, clipBottom);
        if (bottom > top) hits.add(new Hit(x, top, w, bottom - top, action));
    }

    // ------------------------------------------------------------------ input

    @Override
    protected boolean onClick(double mx, double my, int button) {
        double y = my - (1 - open.get()) * 12;
        boolean wasFocused = searchFocused;
        searchFocused = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (inside(mx, y, h.x, h.y, h.w, h.h)) {
                h.action.click(button, mx);
                return true;
            }
        }
        return wasFocused;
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
        if (mx >= columnSplit) rightScroll -= amount * 24;
        else leftScroll -= amount * 24;
        return true;
    }

    @Override
    protected boolean onKey(int key) {
        if (!searchFocused) return false;
        if (key == InputConstants.KEY_ESCAPE || key == InputConstants.KEY_RETURN) {
            searchFocused = false;
            return true;
        }
        if (key == InputConstants.KEY_BACKSPACE) {
            if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
            leftScroll = rightScroll = 0;
            return true;
        }
        return true; // swallow other keys while typing so they don't trigger anything else
    }

    @Override
    protected boolean onChar(int codepoint) {
        if (!searchFocused || Character.isISOControl(codepoint) || query.length() >= 40) return searchFocused;
        query += new String(Character.toChars(codepoint));
        leftScroll = rightScroll = 0;
        return true;
    }

    @Override
    public void onClose() {
        VantageClient.config().save();
        Screens.open(parent);
    }
}
