package com.kwamix.vantage.module;

import com.kwamix.vantage.setting.BooleanSetting;
import com.kwamix.vantage.setting.ColorSetting;
import com.kwamix.vantage.setting.ModeSetting;
import com.kwamix.vantage.setting.NumberSetting;

/** Settings for the client's own look and feel. Always on; shown under "Client" in the GUI. */
public final class ClientSettings extends Module {
    public final ColorSetting accent = add(new ColorSetting("accent", "Accent Color", 0xFF22CCE6));
    public final ModeSetting theme = add(new ModeSetting("theme", "Theme", "Dark", "Dark", "Midnight", "Light"));
    public final BooleanSetting customMenu = add(new BooleanSetting("custom_menu", "Custom Main Menu", true));
    public final BooleanSetting snapping = add(new BooleanSetting("hud_snapping", "HUD Snapping", true));
    public final NumberSetting hudOpacity = add(new NumberSetting("hud_opacity", "HUD Background Opacity", 0.45, 0, 1, 0.05));
    public final BooleanSetting watermark = add(new BooleanSetting("watermark", "Show Watermark", true));

    public ClientSettings() {
        super("client", "Client Settings", "Colors, theme and menus for Vantage itself.", Category.CLIENT, true, true);
    }
}
