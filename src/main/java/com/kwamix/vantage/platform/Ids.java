package com.kwamix.vantage.platform;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

/** Builds namespaced ids. Mojang renamed ResourceLocation to Identifier in 1.21.11. */
public final class Ids {
    private Ids() {}

    //? if >=1.21.11 {
    public static Identifier of(String path) {
        return Identifier.fromNamespaceAndPath("vantage", path);
    }
    //?} else {
    /*public static ResourceLocation of(String path) {
        return ResourceLocation.fromNamespaceAndPath("vantage", path);
    }
    *///?}
}
