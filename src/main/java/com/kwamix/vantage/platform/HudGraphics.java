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
