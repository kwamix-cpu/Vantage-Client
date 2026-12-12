package com.kwamix.vantage.module;

import com.kwamix.vantage.ui.Art;
import com.kwamix.vantage.ui.Bitmap;

/** The sections of the menu sidebar, top to bottom. CLIENT is pinned to the bottom as "Settings". */
public enum Category {
    COMBAT("Combat Coach", Art.ICON_COMBAT),
    HUD("HUD & Overlays", Art.ICON_HUD),
    PERFORMANCE("Performance", Art.ICON_PERFORMANCE),
    KEYBINDS("Keybinds", Art.ICON_KEYBINDS),
    VISUALS("Visuals & Cosmetics", Art.ICON_VISUALS),
    MODS("Mods & Addons", Art.ICON_MODS),
    PROFILES("Profiles", Art.ICON_PROFILES),
    CLIENT("Settings", Art.ICON_SETTINGS);

    public final String displayName;
    public final Bitmap icon;

    Category(String displayName, Bitmap icon) {
        this.displayName = displayName;
        this.icon = icon;
    }
}
