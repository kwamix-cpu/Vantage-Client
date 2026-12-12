package com.kwamix.vantage.ui;

import com.kwamix.vantage.platform.HudGraphics;

/**
 * A small picture stored as runs of same-coloured pixels (x, y, length, argb), drawn with plain
 * fills. It needs no texture, so it draws the same way on every Minecraft version.
 */
public final class Bitmap {
    public final int width, height;
    private final int[] runs;

    public Bitmap(int width, int height, int[] runs) {
        this.width = width;
        this.height = height;
        this.runs = runs;
    }

    /** Draws in full colour, scaled so the picture is {@code size} GUI pixels tall. */
    public void draw(HudGraphics g, int x, int y, float size) {
        draw(g, x, y, size, -1);
    }

    /**
     * Draws scaled so the picture is {@code size} GUI pixels tall. With a tint (not -1) the
     * picture is treated as a mask: each pixel's alpha is kept and its colour replaced by the tint.
     */
    public void draw(HudGraphics g, int x, int y, float size, int tint) {
        float scale = size / height;
        g.push(x, y, scale);
        int tintAlpha = tint == -1 ? 255 : tint >>> 24;
        for (int i = 0; i < runs.length; i += 4) {
            int rx = runs[i], ry = runs[i + 1], len = runs[i + 2], c = runs[i + 3];
            if (tint != -1) {
                int a = (c >>> 24) * tintAlpha / 255;
                c = a << 24 | (tint & 0xFFFFFF);
            }
            g.fill(rx, ry, rx + len, ry + 1, c);
        }
        g.pop();
    }

    public int widthFor(float size) { return Math.round(width * size / height); }
}
