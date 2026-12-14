package com.kwamix.vantage;

import com.kwamix.vantage.config.ConfigManager;
import com.kwamix.vantage.gui.screen.ClickGuiScreen;
import com.kwamix.vantage.module.ClientSettings;
import com.kwamix.vantage.module.ModuleManager;
import com.kwamix.vantage.platform.Hud;
import com.kwamix.vantage.platform.Keys;
import com.kwamix.vantage.platform.Screens;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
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
                if (Screens.current() == null) Screens.open(new ClickGuiScreen(null));
            }
            modules.tick();
        });

        Hud.register(modules::renderHud);
        com.kwamix.vantage.module.hud.Combat.register();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());

        LOGGER.info("Vantage Client {} loaded", version());
    }

    public static boolean isReady() { return modules != null; }
    public static ModuleManager modules() { return modules; }
    public static ClientSettings settings() { return modules.clientSettings(); }
    public static ConfigManager config() { return config; }

    public static String version() {
        return FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString().split("\\+")[0])
                .orElse("dev");
    }

    public static String minecraftVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("?");
    }
}
