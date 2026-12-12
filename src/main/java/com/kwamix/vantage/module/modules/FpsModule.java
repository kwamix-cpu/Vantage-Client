package com.kwamix.vantage.module.modules;

import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;

public final class FpsModule extends HudModule {
    public FpsModule() {
        super("fps", "FPS", "Shows your frames per second.", true, 4, 4);
    }

    @Override
    public void render(HudGraphics g) {
        drawLabel(g, mc.getFps() + " FPS");
    }
}
