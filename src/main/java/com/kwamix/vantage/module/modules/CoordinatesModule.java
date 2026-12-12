package com.kwamix.vantage.module.modules;

import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;

public final class CoordinatesModule extends HudModule {
    public CoordinatesModule() {
        super("coordinates", "Coordinates", "Shows your block position.", false, 4, 18);
    }

    @Override
    public void render(HudGraphics g) {
        var p = mc.player;
        if (p == null) return;
        drawLabel(g, String.format("XYZ: %d, %d, %d", p.getBlockX(), p.getBlockY(), p.getBlockZ()));
    }
}
