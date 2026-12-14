package com.kwamix.vantage.module.hud;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Tracks the reach of your last hit and your current combo, for the Reach and Combo elements. */
public final class Combat {
    private Combat() {}

    private static double lastReach = -1;
    private static long lastHitAt;
    private static int combo;
    private static Entity comboTarget;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            var mc = Minecraft.getInstance();
            if (player != mc.player) return InteractionResult.PASS;
            lastReach = distanceToBox(player.getEyePosition(), entity.getBoundingBox());
            long now = System.currentTimeMillis();
            combo = entity == comboTarget && now - lastHitAt < 2000 ? combo + 1 : 1;
            comboTarget = entity;
            lastHitAt = now;
            return InteractionResult.PASS;
        });
    }

    /** Called every tick: taking damage or waiting too long ends the combo. */
    public static void tick() {
        var p = Minecraft.getInstance().player;
        if (p == null) { combo = 0; return; }
        if (p.hurtTime > 0 || System.currentTimeMillis() - lastHitAt > 2000) combo = 0;
    }

    private static double distanceToBox(Vec3 eye, AABB box) {
        double dx = Math.max(Math.max(box.minX - eye.x, 0), eye.x - box.maxX);
        double dy = Math.max(Math.max(box.minY - eye.y, 0), eye.y - box.maxY);
        double dz = Math.max(Math.max(box.minZ - eye.z, 0), eye.z - box.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Reach of the last hit in blocks, or -1 if there was none in the last 3 seconds. */
    public static double reach() { return System.currentTimeMillis() - lastHitAt < 3000 ? lastReach : -1; }
    public static int combo() { return combo; }
}
