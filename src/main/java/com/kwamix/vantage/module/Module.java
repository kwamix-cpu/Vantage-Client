package com.kwamix.vantage.module;

import com.kwamix.vantage.setting.Setting;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A feature that can be switched on and off from the click GUI.
 * Subclasses register settings in their constructor and override the hooks they need.
 */
public abstract class Module {
    protected static final Minecraft mc = Minecraft.getInstance();

    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final boolean alwaysOn;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String id, String name, String description, Category category, boolean enabledByDefault) {
        this(id, name, description, category, enabledByDefault, false);
    }

    protected Module(String id, String name, String description, Category category, boolean enabledByDefault, boolean alwaysOn) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabledByDefault || alwaysOn;
        this.alwaysOn = alwaysOn;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public final void setEnabled(boolean enabled) {
        if (alwaysOn || this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public final void toggle() { setEnabled(!enabled); }

    protected void onEnable() {}
    protected void onDisable() {}
    /** Called at the end of every client tick (20 times a second) while enabled. */
    public void onTick() {}

    public String id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public boolean isEnabled() { return enabled; }
    /** Settings-only modules (like Client Settings) have no on/off switch. */
    public boolean isAlwaysOn() { return alwaysOn; }
    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
}
