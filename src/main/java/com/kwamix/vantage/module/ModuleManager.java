package com.kwamix.vantage.module;

import com.kwamix.vantage.module.modules.*;
import com.kwamix.vantage.platform.HudGraphics;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        add(new FpsModule());
        add(new CoordinatesModule());
        add(new CpsModule());
        add(new ToggleSprintModule());
    }

    private void add(Module module) { modules.add(module); }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public Optional<Module> byId(String id) {
        return modules.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    public void tick() {
        for (Module m : modules) if (m.isEnabled()) m.onTick();
    }

    public void renderHud(HudGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;
        for (Module m : modules) {
            if (m.isEnabled() && m instanceof HudModule hud) hud.render(g);
        }
    }
}
