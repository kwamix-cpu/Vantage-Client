package com.kwamix.vantage.module;

import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.platform.Screens;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final ClientSettings clientSettings = new ClientSettings();

    public ModuleManager() {
        add(clientSettings);
        add(new WatermarkHud());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Fps());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Cps());
        add(new com.kwamix.vantage.module.hud.KeystrokesHud());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Ping());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Coordinates());
        add(new com.kwamix.vantage.module.hud.ArmorHud());
        add(new com.kwamix.vantage.module.hud.PotionHud());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Direction());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Speed());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Reach());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Combo());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Clock());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Memory());
        add(new com.kwamix.vantage.module.hud.SimpleHuds.Server());
        // Gameplay modules get registered here.
    }

    private void add(Module module) { modules.add(module); }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public List<Module> in(Category category) {
        return modules.stream().filter(m -> m.category() == category).toList();
    }

    public List<HudModule> hud() {
        return modules.stream().filter(m -> m instanceof HudModule).map(m -> (HudModule) m).toList();
    }

    public Optional<Module> byId(String id) {
        return modules.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    public ClientSettings clientSettings() { return clientSettings; }

    public void tick() {
        com.kwamix.vantage.module.hud.Combat.tick();
        for (Module m : modules) if (m.isEnabled()) m.onTick();
    }

    public void renderHud(HudGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (Screens.hudHidden() || mc.player == null) return;
        if (Screens.current() instanceof com.kwamix.vantage.gui.screen.HudEditorScreen) return; // the editor draws them itself
        com.kwamix.vantage.module.hud.Clicks.poll();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        for (HudModule m : hud()) {
            if (m.isEnabled() && m.visible()) m.render(g, w, h, false);
        }
    }
}
