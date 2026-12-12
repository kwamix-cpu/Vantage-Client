package com.kwamix.vantage.mixin;

import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.gui.screen.VantageTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Swaps the vanilla title screen for Vantage's whenever the game opens it (Gui.setScreen from 26.2). */
//? if >=26.2 {
@Mixin(net.minecraft.client.gui.Gui.class)
//?} else {
/*@Mixin(Minecraft.class)
*///?}
public abstract class MinecraftMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen vantage$replaceTitleScreen(Screen screen) {
        if (screen instanceof TitleScreen
                && !VantageTitleScreen.openingVanilla
                && VantageClient.isReady()
                && VantageClient.settings().customMenu.get()) {
            return new VantageTitleScreen();
        }
        return screen;
    }
}
