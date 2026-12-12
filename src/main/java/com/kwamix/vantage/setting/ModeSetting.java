package com.kwamix.vantage.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

/** Pick one option from a fixed list. */
public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String id, String name, String defaultValue, String... modes) {
        super(id, name, defaultValue);
        this.modes = List.of(modes);
    }

    public void cycle(int direction) {
        int i = modes.indexOf(value);
        value = modes.get(Math.floorMod(i + direction, modes.size()));
    }

    public boolean is(String mode) { return value.equals(mode); }
    public List<String> modes() { return modes; }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement json) {
        String v = json.getAsString();
        if (modes.contains(v)) value = v;
    }
}
