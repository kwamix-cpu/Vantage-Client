package com.kwamix.vantage.module.modules;

import com.kwamix.vantage.module.Category;
import com.kwamix.vantage.module.Module;

/** Keeps the sprint key held so you never have to hold it yourself. */
public final class ToggleSprintModule extends Module {
    public ToggleSprintModule() {
        super("toggle_sprint", "Toggle Sprint", "Always sprint when moving forward.", Category.PLAYER, false);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.screen == null) mc.options.keySprint.setDown(true);
    }

    @Override
    protected void onDisable() {
        mc.options.keySprint.setDown(false);
    }
}
