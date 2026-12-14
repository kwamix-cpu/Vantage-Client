package com.kwamix.vantage.module.hud;

import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;

/**
 * Counts attack and use clicks over the last second. Polled once per frame from the HUD renderer,
 * which works the same on every version without hooking the mouse.
 */
public final class Clicks {
    private Clicks() {}

    private static final ArrayDeque<Long> left = new ArrayDeque<>();
    private static final ArrayDeque<Long> right = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;

    public static void poll() {
        var options = Minecraft.getInstance().options;
        long now = System.currentTimeMillis();
        boolean l = options.keyAttack.isDown();
        boolean r = options.keyUse.isDown();
        if (l && !wasLeft) left.addLast(now);
        if (r && !wasRight) right.addLast(now);
        wasLeft = l;
        wasRight = r;
        while (!left.isEmpty() && now - left.peekFirst() > 1000) left.pollFirst();
        while (!right.isEmpty() && now - right.peekFirst() > 1000) right.pollFirst();
    }

    public static int left() { return left.size(); }
    public static int right() { return right.size(); }
}
