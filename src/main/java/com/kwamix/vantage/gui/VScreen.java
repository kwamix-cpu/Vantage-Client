package com.kwamix.vantage.gui;

import com.kwamix.vantage.platform.HudGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.CharacterEvent;
//?}

/**
 * Base class for every Vantage screen. It turns Minecraft's version-specific render and input
 * methods into one simple set of hooks, so screens are written once for all versions.
 */
public abstract class VScreen extends Screen {
    protected VScreen(String title) {
        super(Component.literal(title));
    }

    /** Draw the screen. Called every frame after the vanilla background. */
    protected abstract void draw(HudGraphics g, int mouseX, int mouseY, float delta);

    protected boolean onClick(double x, double y, int button) { return false; }
    protected boolean onRelease(double x, double y, int button) { return false; }
    protected boolean onDrag(double x, double y, int button, double dx, double dy) { return false; }
    protected boolean onScroll(double x, double y, double amount) { return false; }
    /** @param key an InputConstants.KEY_* code */
    protected boolean onKey(int key) { return false; }
    /** A typed character, for text boxes. */
    protected boolean onChar(int codepoint) { return false; }

    @Override
    public boolean isPauseScreen() { return false; }

    // ---- version glue below ----

    //? if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        draw(new HudGraphics(graphics), mouseX, mouseY, delta);
    }
    //?} else {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        draw(new HudGraphics(graphics), mouseX, mouseY, delta);
    }
    *///?}

    // In a world, vanilla blurs the whole game behind every screen, which costs a lot of frame time.
    // Vantage screens draw their own dim overlay instead, so the blur is skipped there.
    //? if >=26.1 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (minecraft != null && minecraft.level != null) return;
        super.extractBackground(graphics, mouseX, mouseY, delta);
    }
    //?} else {
    /*@Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (minecraft != null && minecraft.level != null) return;
        super.renderBackground(graphics, mouseX, mouseY, delta);
    }
    *///?}

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return onClick(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return onRelease(event.x(), event.y(), event.button()) || super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return onDrag(event.x(), event.y(), event.button(), dx, dy) || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return onKey(event.key()) || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return onChar(event.codepoint()) || super.charTyped(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double x, double y, int button) {
        return onClick(x, y, button) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return onRelease(x, y, button) || super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return onDrag(x, y, button, dx, dy) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return onKey(key) || super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return onChar(chr) || super.charTyped(chr, modifiers);
    }
    *///?}

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        return onScroll(x, y, vertical) || super.mouseScrolled(x, y, horizontal, vertical);
    }

    protected static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }
}
