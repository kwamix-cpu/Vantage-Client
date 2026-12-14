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

    private static final String CIRCLE = "textures/gui/circle.png";
    private static final int CIRCLE_SIZE = 64;

    /** A filled rectangle with smooth rounded corners: three fills and four corner quarters. */
    public void rounded(int x1, int y1, int x2, int y2, int radius, int color) {
        int r = Math.min(radius, Math.min((x2 - x1) / 2, (y2 - y1) / 2));
        if (r <= 0) { fill(x1, y1, x2, y2, color); return; }
        if ((color >>> 24) == 0) return;
        fill(x1 + r, y1, x2 - r, y2, color);
        fill(x1, y1 + r, x1 + r, y2 - r, color);
        fill(x2 - r, y1 + r, x2, y2 - r, color);
        corners(x1, y1, x2, y2, r, color, color);
    }

    /** The four corner quarters of a rounded rectangle; left corners use one colour, right the other. */
    private void corners(int x1, int y1, int x2, int y2, int r, int left, int right) {
        int half = CIRCLE_SIZE / 2;
        image(CIRCLE, x1, y1, r, r, 0, 0, half, half, CIRCLE_SIZE, CIRCLE_SIZE, left);
        image(CIRCLE, x2 - r, y1, r, r, half, 0, half, half, CIRCLE_SIZE, CIRCLE_SIZE, right);
        image(CIRCLE, x1, y2 - r, r, r, 0, half, half, half, CIRCLE_SIZE, CIRCLE_SIZE, left);
        image(CIRCLE, x2 - r, y2 - r, r, r, half, half, half, half, CIRCLE_SIZE, CIRCLE_SIZE, right);
    }

    /** Left-to-right gradient, drawn as thin vertical strips. */
    public void hGradient(int x1, int y1, int x2, int y2, int left, int right) {
        int w = x2 - x1;
        if (w <= 0) return;
        int step = Math.max(2, w / 16);
        for (int x = x1; x < x2; x += step) {
            int e = Math.min(x2, x + step);
            fill(x, y1, e, y2, com.kwamix.vantage.ui.Theme.blend(left, right, (x - x1 + step / 2.0) / w));
        }
    }

    /** A rounded rectangle filled with a left-to-right gradient. */
    public void roundedGradient(int x1, int y1, int x2, int y2, int radius, int left, int right) {
        int r = Math.min(radius, Math.min((x2 - x1) / 2, (y2 - y1) / 2));
        if (r <= 0) { hGradient(x1, y1, x2, y2, left, right); return; }
        hGradient(x1 + r, y1, x2 - r, y2, left, right);
        fill(x1, y1 + r, x1 + r, y2 - r, left);
        fill(x2 - r, y1 + r, x2, y2 - r, right);
        corners(x1, y1, x2, y2, r, left, right);
    }

    /** A one-pixel rounded border. */
    public void roundedOutline(int x1, int y1, int x2, int y2, int radius, int color, int inside) {
        rounded(x1, y1, x2, y2, radius, color);
        rounded(x1 + 1, y1 + 1, x2 - 1, y2 - 1, Math.max(0, radius - 1), inside);
    }

    // ---- items ----

    /** Draws an item icon (16x16) with its count and durability bar. */
    public void item(net.minecraft.world.item.ItemStack stack, int x, int y) {
        //? if >=26.1 {
        graphics.item(stack, x, y);
        graphics.itemDecorations(Minecraft.getInstance().font, stack, x, y);
        //?} else {
        /*graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
        *///?}
    }

    // ---- textures ----

    /**
     * Draws a region of a texture from assets/vantage/{@code path}, stretched to w x h and
     * multiplied by an ARGB tint (0xFFFFFFFF draws it as-is).
     */
    public void image(String path, int x, int y, int w, int h, int u, int v, int regionW, int regionH,
                      int texW, int texH, int tint) {
        if (w <= 0 || h <= 0 || (tint >>> 24) == 0) return;
        var id = Ids.of(path);
        //? if >=1.21.6 {
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, id, x, y, u, v, w, h, regionW, regionH, texW, texH, tint);
        //?} else if >=1.21.2 {
        /*graphics.blit(net.minecraft.client.renderer.RenderType::guiTextured, id, x, y, u, v, w, h, regionW, regionH, texW, texH, tint);
        *///?} else {
        /*com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        graphics.setColor((tint >> 16 & 255) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f, (tint >>> 24) / 255f);
        graphics.blit(id, x, y, w, h, u, v, regionW, regionH, texW, texH);
        graphics.setColor(1, 1, 1, 1);
        *///?}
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
