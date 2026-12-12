package com.kwamix.vantage.module.modules;

import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Clicks per second for left and right mouse buttons.
 * Clicks are detected by watching the attack/use keys change state each frame.
 */
public final class CpsModule extends HudModule {
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean leftWasDown;
    private boolean rightWasDown;

    public CpsModule() {
        super("cps", "CPS", "Shows your clicks per second.", true, 4, 32);
    }

    @Override
    public void render(HudGraphics g) {
        long now = System.currentTimeMillis();
        boolean leftDown = mc.options.keyAttack.isDown();
        boolean rightDown = mc.options.keyUse.isDown();
        if (leftDown && !leftWasDown) left.addLast(now);
        if (rightDown && !rightWasDown) right.addLast(now);
        leftWasDown = leftDown;
        rightWasDown = rightDown;
        prune(left, now);
        prune(right, now);
        drawLabel(g, left.size() + " | " + right.size() + " CPS");
    }

    private static void prune(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.removeFirst();
    }
}
