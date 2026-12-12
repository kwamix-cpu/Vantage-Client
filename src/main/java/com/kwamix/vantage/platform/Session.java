package com.kwamix.vantage.platform;

import net.minecraft.client.Minecraft;

/** Who is playing and how the connection looks, for the menu's top bar. */
public final class Session {
    private Session() {}

    public enum Link { MENU, SINGLEPLAYER, MULTIPLAYER }

    public static String name() { return Minecraft.getInstance().getUser().getName(); }

    public static int fps() { return Minecraft.getInstance().getFps(); }

    public static Link link() {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) return Link.MENU;
        return mc.hasSingleplayerServer() ? Link.SINGLEPLAYER : Link.MULTIPLAYER;
    }

    /** Round-trip time to the server in ms, or -1 when not on a server. */
    public static int ping() {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) return -1;
        var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? -1 : info.getLatency();
    }
}
