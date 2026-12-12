package com.kwamix.vantage.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** An ARGB colour. The GUI cycles through a palette; a full picker can come later. */
public final class ColorSetting extends Setting<Integer> {
    public static final int[] PALETTE = {
        0xFF22CCE6, // cyan
        0xFF5A8CFF, // blue
        0xFF8B5CF6, // violet
        0xFFEC4899, // pink
        0xFFEF4444, // red
        0xFFF59E0B, // amber
        0xFF22C55E, // green
        0xFF14B8A6, // teal
        0xFFFFFFFF, // white
    };

    public ColorSetting(String id, String name, int defaultValue) { super(id, name, defaultValue); }

    public void cycle(int direction) {
        int index = 0;
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == value) index = i;
        value = PALETTE[Math.floorMod(index + direction, PALETTE.length)];
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(String.format("#%08X", value)); }
    @Override public void fromJson(JsonElement json) {
        value = (int) Long.parseLong(json.getAsString().replace("#", ""), 16);
    }
}
