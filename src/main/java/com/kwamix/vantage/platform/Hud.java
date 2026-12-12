package com.kwamix.vantage.platform;

import java.util.function.Consumer;

//? if >=1.21.6 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?}

/** Hooks a single draw callback into the in-game HUD on every supported version. */
public final class Hud {
    private Hud() {}

    public static void register(Consumer<HudGraphics> renderer) {
        //? if >=1.21.6 {
        HudElementRegistry.addLast(Ids.of("hud"), (graphics, delta) -> renderer.accept(new HudGraphics(graphics)));
        //?} else {
        /*HudRenderCallback.EVENT.register((graphics, delta) -> renderer.accept(new HudGraphics(graphics)));
        *///?}
    }
}
