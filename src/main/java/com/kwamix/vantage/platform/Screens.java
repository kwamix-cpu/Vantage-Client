package com.kwamix.vantage.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;

/** Opening and reading the current screen. 26.2 moved screen handling from Minecraft to Gui. */
public final class Screens {
    private Screens() {}

    public static Screen current() {
        //? if >=26.2 {
        return Minecraft.getInstance().gui.screen();
        //?} else {
        /*return Minecraft.getInstance().screen;
        *///?}
    }

    public static void open(Screen screen) {
        //? if >=26.2 {
        Minecraft.getInstance().gui.setScreen(screen);
        //?} else {
        /*Minecraft.getInstance().setScreen(screen);
        *///?}
    }

    /** True when F1 has hidden the HUD. From 26.2 the HUD hook is skipped by the game itself then. */
    public static boolean hudHidden() {
        //? if >=26.2 {
        return false;
        //?} else {
        /*return Minecraft.getInstance().options.hideGui;
        *///?}
    }

    /** Vanilla's options screen. 26.1 and 26.2 added a flag (false when opened from the title screen); 26.3 removed it. */
    public static Screen options(Screen parent) {
        var mc = Minecraft.getInstance();
        //? if >=26.1 <26.3 {
        /*return new OptionsScreen(parent, mc.options, false);
        *///?} else {
        return new OptionsScreen(parent, mc.options);
        //?}
    }
}
