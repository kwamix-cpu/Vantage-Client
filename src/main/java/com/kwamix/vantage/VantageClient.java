package com.kwamix.vantage;

import com.kwamix.vantage.config.ConfigManager;
import com.kwamix.vantage.gui.VantageMenuScreen;
import com.kwamix.vantage.module.ModuleManager;
import com.kwamix.vantage.platform.Hud;
import com.kwamix.vantage.platform.Keys;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VantageClient implements ClientModInitializer {
    public static final String MOD_ID = "vantage";
    public static final Logger LOGGER = LoggerFactory.getLogger("Vantage");

    private static ModuleManager modules;
    private static ConfigManager config;
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        config = new ConfigManager(modules);
        config.load();

        menuKey = Keys.register("menu", InputConstants.KEY_RSHIFT);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new VantageMenuScreen());
            }
            modules.tick();
        });

        Hud.register(modules::renderHud);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());

        LOGGER.info("Vantage Client loaded with {} modules", modules.all().size());
    }

    public static ModuleManager modules() { return modules; }
    public static ConfigManager config() { return config; }
}
