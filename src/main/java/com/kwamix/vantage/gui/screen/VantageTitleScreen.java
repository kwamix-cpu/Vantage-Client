package com.kwamix.vantage.gui.screen;

import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.gui.VScreen;
import com.kwamix.vantage.gui.widget.VButton;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.ui.Anim;
import com.kwamix.vantage.ui.Theme;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

import java.util.ArrayList;
import java.util.List;

/** Vantage's main menu. Replaces the vanilla title screen when "Custom Main Menu" is on. */
public final class VantageTitleScreen extends VScreen {
    /** Set while opening the vanilla menu on purpose, so it isn't swapped back out. */
    public static boolean openingVanilla;

    private final List<VButton> buttons = new ArrayList<>();
    private VButton vanilla;
    private final Anim fade = new Anim(0, 6);

    public VantageTitleScreen() {
        super("Vantage");
    }

    @Override
    protected void init() {
        buttons.clear();
        int bw = 170, bh = 22, gap = 6;
        int x = Math.max(30, width / 10);
        int y = height / 2 - 30;
        buttons.add(new VButton("Singleplayer", true, () -> minecraft.setScreen(new SelectWorldScreen(this))).bounds(x, y, bw, bh));
        buttons.add(new VButton("Multiplayer", false, () -> minecraft.setScreen(new JoinMultiplayerScreen(this))).bounds(x, y += bh + gap, bw, bh));
        buttons.add(new VButton("Options", false, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))).bounds(x, y += bh + gap, bw, bh));
        buttons.add(new VButton("Vantage Settings", false, () -> minecraft.setScreen(new ClickGuiScreen(this))).bounds(x, y += bh + gap, bw, bh));
        buttons.add(new VButton("Quit Game", false, () -> minecraft.stop()).bounds(x, y += bh + gap, bw, bh));

        vanilla = new VButton("Vanilla Menu", false, () -> {
            openingVanilla = true;
            minecraft.setScreen(new TitleScreen());
            openingVanilla = false;
        }).bounds(width - 96, height - 28, 88, 20);
    }

    @Override
    protected void draw(HudGraphics g, int mx, int my, float delta) {
        double t = fade.update(1);

        // darken the left side so the menu reads well over the panorama
        int left = Math.max(30, width / 10);
        g.gradient(0, 0, left + 220, height, 0xC0080A10, 0xC0080A10);
        g.fill(left + 220, 0, left + 260, height, 0x60080A10);

        int titleY = height / 2 - 92;
        int slide = (int) Math.round((1 - t) * 20);
        g.scaledText("VANTAGE", left, titleY - slide, 3.5f, Theme.accent(), true);
        g.text("PvP Client", left + 2, titleY + 34 - slide, 0xFFC8CCD8, true);
        g.fill(left + 2, titleY + 46 - slide, left + 52, titleY + 47 - slide, Theme.accent());

        for (VButton b : buttons) b.render(g, mx, my);
        vanilla.render(g, mx, my);

        String info = "Minecraft " + VantageClient.minecraftVersion() + "  |  Vantage " + VantageClient.version();
        g.text(info, 8, height - 14, 0xA0FFFFFF, true);
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        for (VButton b : buttons) if (b.click(mx, my, button)) return true;
        return vanilla.click(mx, my, button);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
