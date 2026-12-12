package com.kwamix.vantage.platform;

import net.minecraft.client.Minecraft;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

/**
 * A thin wrapper around Minecraft's 2D drawing object, so modules never
 * touch version-specific classes. 26.1 replaced GuiGraphics with GuiGraphicsExtractor.
 */
public final class HudGraphics {
    //? if >=26.1 {
    private final GuiGraphicsExtractor graphics;
    public HudGraphics(GuiGraphicsExtractor graphics) { this.graphics = graphics; }
    //?} else {
    /*private final GuiGraphics graphics;
    public HudGraphics(GuiGraphics graphics) { this.graphics = graphics; }
    *///?}

    /** Draws text. Color is ARGB, e.g. 0xFFFFFFFF for opaque white. */
    public void text(String text, int x, int y, int color, boolean shadow) {
        var font = Minecraft.getInstance().font;
        //? if >=26.1 {
        graphics.text(font, text, x, y, color, shadow);
        //?} else {
        /*graphics.drawString(font, text, x, y, color, shadow);
        *///?}
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    public int textWidth(String text) {
        return Minecraft.getInstance().font.width(text);
    }

    public int lineHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }
}
