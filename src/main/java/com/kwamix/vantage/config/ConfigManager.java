package com.kwamix.vantage.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.module.Module;
import com.kwamix.vantage.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves which modules are on and where HUD modules sit, in config/vantage.json. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("vantage.json");
    private final ModuleManager modules;

    public ConfigManager(ModuleManager modules) { this.modules = modules; }

    public void load() {
        if (!Files.exists(file)) return;
        try {
            JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
            JsonObject saved = root.getAsJsonObject("modules");
            if (saved == null) return;
            for (Module m : modules.all()) {
                JsonObject o = saved.getAsJsonObject(m.id());
                if (o == null) continue;
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
                if (m instanceof HudModule hud && o.has("x") && o.has("y")) {
                    hud.setPosition(o.get("x").getAsInt(), o.get("y").getAsInt());
                }
            }
        } catch (Exception e) {
            VantageClient.LOGGER.error("Could not read {}, using defaults", file, e);
        }
    }

    public void save() {
        JsonObject saved = new JsonObject();
        for (Module m : modules.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            if (m instanceof HudModule hud) {
                o.addProperty("x", hud.x());
                o.addProperty("y", hud.y());
            }
            saved.add(m.id(), o);
        }
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("modules", saved);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root));
        } catch (IOException e) {
            VantageClient.LOGGER.error("Could not save {}", file, e);
        }
    }
}
