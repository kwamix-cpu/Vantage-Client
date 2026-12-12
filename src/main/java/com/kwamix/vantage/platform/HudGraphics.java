package com.kwamix.vantage.platform;

import net.minecraft.client.Minecraft;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

/**
 * Wraps Minecraft's 2D drawing object so the UI never touches version-specific classes.
 * 26.1 replaced GuiGraphics with GuiGraphicsExtractor; 1.21.6 moved the pose stack to 2D matrices.
 * Every Vantage screen and HUD element draws through this class.
 */
public final class HudGraphics {
    //? if >=26.1 {
    private final GuiGraphicsExtractor graphics;
    public HudGraphics(GuiGraphicsExtractor graphics) { this.graphics = graphics; }
    //?} else {
    /*private final GuiGraphics graphics;
    public HudGraphics(GuiGraphics graphics) { this.graphics = graphics; }
    *///?}

    // ---- text ----

    /** Draws text. Color is ARGB, e.g. 0xFFFFFFFF for opaque white. */
    public void text(String text, int x, int y, int color, boolean shadow) {
        var font = Minecraft.getInstance().font;
        //? if >=26.1 {
        graphics.text(font, text, x, y, color, shadow);
        //?} else {
        /*graphics.drawString(font, text, x, y, color, shadow);
        *///?}
    }

    public void centeredText(String text, int centerX, int y, int color, boolean shadow) {
        text(text, centerX - textWidth(text) / 2, y, color, shadow);
    }

    /** Draws text scaled around its top-left corner. */
    public void scaledText(String text, int x, int y, float scale, int color, boolean shadow) {
        push(x, y, scale);
        text(text, 0, 0, color, shadow);
        pop();
    }

    public int textWidth(String text) { return Minecraft.getInstance().font.width(text); }
    public int lineHeight() { return Minecraft.getInstance().font.lineHeight; }

    // ---- shapes ----

    public void fill(int x1, int y1, int x2, int y2, int color) {
        if (x2 <= x1 || y2 <= y1 || (color >>> 24) == 0) return;
        graphics.fill(x1, y1, x2, y2, color);
    }

    public void gradient(int x1, int y1, int x2, int y2, int top, int bottom) {
        graphics.fillGradient(x1, y1, x2, y2, top, bottom);
    }

    public void outline(int x1, int y1, int x2, int y2, int color) {
        fill(x1, y1, x2, y1 + 1, color);
        fill(x1, y2 - 1, x2, y2, color);
        fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
        fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
    }

    /** A filled rectangle with rounded corners, built from horizontal strips. */
    public void rounded(int x1, int y1, int x2, int y2, int radius, int color) {
        int r = Math.min(radius, Math.min((x2 - x1) / 2, (y2 - y1) / 2));
        if (r <= 0) { fill(x1, y1, x2, y2, color); return; }
        fill(x1, y1 + r, x2, y2 - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, color);
            fill(x1 + inset, y2 - i - 1, x2 - inset, y2 - i, color);
        }
    }

    /** Left-to-right gradient, drawn as thin vertical strips. */
    public void hGradient(int x1, int y1, int x2, int y2, int left, int right) {
        int w = x2 - x1;
        if (w <= 0) return;
        int step = Math.max(1, w / 48);
        for (int x = x1; x < x2; x += step) {
            int e = Math.min(x2, x + step);
            fill(x, y1, e, y2, com.kwamix.vantage.ui.Theme.blend(left, right, (x - x1 + step / 2.0) / w));
        }
    }

    /** A rounded rectangle filled with a left-to-right gradient. */
    public void roundedGradient(int x1, int y1, int x2, int y2, int radius, int left, int right) {
        int w = x2 - x1;
        int r = Math.min(radius, Math.min(w / 2, (y2 - y1) / 2));
        if (w <= 0) return;
        for (int x = x1; x < x2; x++) {
            int inset = 0;
            int fromEdge = Math.min(x - x1, x2 - 1 - x);
            if (fromEdge < r) {
                double dx = r - fromEdge - 0.5;
                inset = (int) Math.round(r - Math.sqrt(r * r - dx * dx));
            }
            // merge columns that share an inset into one strip
            int e = x + 1;
            while (e < x2 && e - x < Math.max(1, w / 48) && Math.min(e - x1, x2 - 1 - e) >= r) e++;
            fill(x, y1 + inset, e, y2 - inset, com.kwamix.vantage.ui.Theme.blend(left, right, (x - x1) / (double) w));
            x = e - 1;
        }
    }

    /** A one-pixel rounded border. */
    public void roundedOutline(int x1, int y1, int x2, int y2, int radius, int color, int inside) {
        rounded(x1, y1, x2, y2, radius, color);
        rounded(x1 + 1, y1 + 1, x2 - 1, y2 - 1, Math.max(0, radius - 1), inside);
    }

    // ---- clipping and transforms ----

    public void scissor(int x1, int y1, int x2, int y2) { graphics.enableScissor(x1, y1, x2, y2); }
    public void endScissor() { graphics.disableScissor(); }

    public void push(float translateX, float translateY, float scale) {
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        graphics.pose().translate(translateX, translateY);
        graphics.pose().scale(scale, scale);
        //?} else {
        /*graphics.pose().pushPose();
        graphics.pose().translate(translateX, translateY, 0);
        graphics.pose().scale(scale, scale, 1);
        *///?}
    }

    public void pop() {
        //? if >=1.21.6 {
        graphics.pose().popMatrix();
        //?} else {
        /*graphics.pose().popPose();
        *///?}
    }
}
