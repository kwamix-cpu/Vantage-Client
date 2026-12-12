package com.kwamix.vantage.gui.screen;

import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.gui.VScreen;
import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.platform.Screens;
import com.kwamix.vantage.ui.Theme;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/**
 * Drag HUD elements into place. Elements snap to screen edges, the centre lines
 * and each other's edges, with guide lines shown while snapped.
 */
public final class HudEditorScreen extends VScreen {
    private static final int SNAP = 4;

    private final Screen parent;
    private HudModule dragging;
    private int grabX, grabY;
    private Integer guideX, guideY;

    public HudEditorScreen(Screen parent) {
        super("Edit HUD");
        this.parent = parent;
    }

    private List<HudModule> elements() {
        return VantageClient.modules().hud().stream().filter(m -> m.isEnabled() && m.visible()).toList();
    }

    @Override
    protected void draw(HudGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x50000000);

        // faint grid and centre lines
        for (int x = 0; x < width; x += 20) g.fill(x, 0, x + 1, height, 0x10FFFFFF);
        for (int y = 0; y < height; y += 20) g.fill(0, y, width, y + 1, 0x10FFFFFF);
        g.fill(width / 2, 0, width / 2 + 1, height, 0x25FFFFFF);
        g.fill(0, height / 2, width, height / 2 + 1, 0x25FFFFFF);

        for (HudModule m : elements()) {
            m.render(g, width, height, true);
            int x = m.x(width), y = m.y(height);
            boolean hot = m == dragging || inside(mx, my, x, y, m.width(), m.height());
            g.outline(x - 1, y - 1, x + m.width() + 1, y + m.height() + 1, hot ? Theme.accent() : 0x60FFFFFF);
            if (hot) g.text(m.name(), x, y + m.height() + 3, Theme.accent(), true);
        }

        if (dragging != null) {
            if (guideX != null) g.fill(guideX, 0, guideX + 1, height, Theme.accent());
            if (guideY != null) g.fill(0, guideY, width, guideY + 1, Theme.accent());
        }

        if (elements().isEmpty()) {
            g.centeredText("No HUD elements are turned on.", width / 2, height / 2 - 10, 0xFFFFFFFF, true);
            g.centeredText("Turn some on in the HUD tab, then come back.", width / 2, height / 2 + 2, 0xFFB0B0B0, true);
        }

        String hint = "Drag to move  |  Esc to go back";
        int hw = g.textWidth(hint) + 16;
        g.rounded(width / 2 - hw / 2, height - 26, width / 2 + hw / 2, height - 8, 4, 0xC0101218);
        g.centeredText(hint, width / 2, height - 21, 0xFFE0E0E0, false);
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (button != 0) return false;
        List<HudModule> list = elements();
        for (int i = list.size() - 1; i >= 0; i--) {
            HudModule m = list.get(i);
            int x = m.x(width), y = m.y(height);
            if (inside(mx, my, x, y, m.width(), m.height())) {
                dragging = m;
                grabX = (int) mx - x;
                grabY = (int) my - y;
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean onDrag(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        int w = dragging.width(), h = dragging.height();
        int x = (int) mx - grabX;
        int y = (int) my - grabY;
        guideX = null;
        guideY = null;

        if (VantageClient.settings().snapping.get()) {
            int[] sx = snap(x, w, width, true);
            x = sx[0];
            if (sx[1] >= 0) guideX = sx[1];
            int[] sy = snap(y, h, height, false);
            y = sy[0];
            if (sy[1] >= 0) guideY = sy[1];
        }

        x = Math.max(0, Math.min(width - w, x));
        y = Math.max(0, Math.min(height - h, y));
        dragging.setPixelPosition(x, y, width, height);
        return true;
    }

    /** Returns {snapped position, guide line or -1}. */
    private int[] snap(int pos, int size, int screen, boolean horizontal) {
        // screen edges and centre
        if (Math.abs(pos) <= SNAP) return new int[]{0, 0};
        if (Math.abs(pos + size - screen) <= SNAP) return new int[]{screen - size, screen - 1};
        if (Math.abs(pos + size / 2 - screen / 2) <= SNAP) return new int[]{screen / 2 - size / 2, screen / 2};
        // other elements' edges
        for (HudModule o : elements()) {
            if (o == dragging) continue;
            int start = horizontal ? o.x(width) : o.y(height);
            int end = start + (horizontal ? o.width() : o.height());
            if (Math.abs(pos - start) <= SNAP) return new int[]{start, start};
            if (Math.abs(pos - end) <= SNAP) return new int[]{end, end};
            if (Math.abs(pos + size - start) <= SNAP) return new int[]{start - size, start};
            if (Math.abs(pos + size - end) <= SNAP) return new int[]{end - size, end};
        }
        return new int[]{pos, -1};
    }

    @Override
    protected boolean onRelease(double mx, double my, int button) {
        dragging = null;
        guideX = null;
        guideY = null;
        return false;
    }

    @Override
    public void onClose() {
        VantageClient.config().save();
        Screens.open(parent);
    }
}
