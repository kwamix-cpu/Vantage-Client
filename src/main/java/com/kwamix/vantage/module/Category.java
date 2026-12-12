package com.kwamix.vantage.module;

public enum Category {
    HUD("HUD"),
    COMBAT("Combat"),
    PLAYER("Player"),
    RENDER("Render"),
    CLIENT("Client");

    public final String displayName;

    Category(String displayName) { this.displayName = displayName; }
}
