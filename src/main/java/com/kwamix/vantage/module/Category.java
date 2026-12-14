package com.kwamix.vantage.module;

import com.kwamix.vantage.ui.Icon;


/** The sections of the menu sidebar, top to bottom. CLIENT is pinned to the bottom as "Settings". */
public enum Category {
    COMBAT("Combat Coach", Icon.COMBAT),
    HUD("HUD & Overlays", Icon.HUD),
    PERFORMANCE("Performance", Icon.PERFORMANCE),
    KEYBINDS("Keybinds", Icon.KEYBINDS),
    VISUALS("Visuals & Cosmetics", Icon.VISUALS),
    MODS("Mods & Addons", Icon.MODS),
    PROFILES("Profiles", Icon.PROFILES),
    CLIENT("Settings", Icon.SETTINGS);

    public final String displayName;
    public final Icon icon;

    Category(String displayName, Icon icon) {
        this.displayName = displayName;
        this.icon = icon;
    }
}
