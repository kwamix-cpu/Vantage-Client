package com.kwamix.vantage.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}

/** Registers key bindings. Categories became objects in 1.21.9; Fabric renamed its helper in 26.1. */
public final class Keys {
    private Keys() {}

    //? if >=1.21.9 {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Ids.of("main"));
    //?} else {
    /*private static final String CATEGORY = "key.categories.vantage";
    *///?}

    //? if >=26.3 {
    private static final InputConstants.Type KEYBOARD = InputConstants.Type.KEYBOARD;
    //?} else {
    /*private static final InputConstants.Type KEYBOARD = InputConstants.Type.KEYSYM;
    *///?}

    /** @param key an InputConstants.KEY_* value */
    public static KeyMapping register(String name, int key) {
        KeyMapping mapping = new KeyMapping("key.vantage." + name, KEYBOARD, key, CATEGORY);
        //? if >=26.1 {
        return KeyMappingHelper.registerKeyMapping(mapping);
        //?} else {
        /*return KeyBindingHelper.registerKeyBinding(mapping);
        *///?}
    }
}
