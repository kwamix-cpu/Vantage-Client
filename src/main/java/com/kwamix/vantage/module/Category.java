package com.kwamix.vantage.module;

public enum Category {
    HUD("HUD"),
    PLAYER("Player"),
    RENDER("Render");

    public final String displayName;

    Category(String displayName) { this.displayName = displayName; }
}
