package com.kwamix.vantage.module.hud;

import com.kwamix.vantage.platform.Session;
import com.kwamix.vantage.setting.BooleanSetting;
import com.kwamix.vantage.setting.ModeSetting;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** The one-line HUD elements. Each is small, so they live together here. */
public final class SimpleHuds {
    private SimpleHuds() {}

    public static final class Fps extends TextHud {
        public Fps() { super("fps", "FPS", "Frames per second.", true, 0.0, 0.07); }
        @Override protected String label() { return "FPS"; }
        @Override protected String value(boolean editing) { return String.valueOf(Session.fps()); }
    }

    public static final class Cps extends TextHud {
        private final BooleanSetting showRight = add(new BooleanSetting("show_right", "Show Right Click", true));
        public Cps() { super("cps", "CPS", "Clicks per second, left and right.", true, 0.0, 0.14); }
        @Override protected String label() { return "CPS"; }
        @Override protected String value(boolean editing) {
            return showRight.get() ? Clicks.left() + " | " + Clicks.right() : String.valueOf(Clicks.left());
        }
    }

    public static final class Ping extends TextHud {
        public Ping() { super("ping", "Ping", "Your latency to the server.", true, 0.0, 0.21); }
        @Override protected String label() { return "Ping"; }
        @Override protected String value(boolean editing) {
            int p = Session.ping();
            if (Session.link() == Session.Link.SINGLEPLAYER) return "Local";
            if (p < 0) return Session.link() == Session.Link.SINGLEPLAYER ? "Local" : editing ? "32ms" : "-";
            return p + "ms";
        }
    }

    public static final class Coordinates extends TextHud {
        private final BooleanSetting decimals = add(new BooleanSetting("decimals", "Show Decimals", false));
        public Coordinates() { super("coordinates", "Coordinates", "Your X, Y and Z position.", true, 0.0, 0.28); }
        @Override protected String label() { return "XYZ"; }
        @Override protected String value(boolean editing) {
            if (!inWorld()) return "128 64 -256";
            var p = mc.player;
            if (decimals.get()) return String.format(Locale.ROOT, "%.1f %.1f %.1f", p.getX(), p.getY(), p.getZ());
            var b = p.blockPosition();
            return b.getX() + " " + b.getY() + " " + b.getZ();
        }
    }

    public static final class Direction extends TextHud {
        private static final String[] NAMES = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        private final BooleanSetting showYaw = add(new BooleanSetting("show_yaw", "Show Degrees", true));
        public Direction() { super("direction", "Direction", "Which way you are facing.", false, 0.0, 0.35); }
        @Override protected String label() { return "Facing"; }
        @Override protected String value(boolean editing) {
            float yaw = inWorld() ? mc.player.getYRot() : 180f;
            float wrapped = ((yaw % 360) + 360) % 360;
            String name = NAMES[Math.round(wrapped / 45f) % 8];
            return showYaw.get() ? name + " (" + Math.round(wrapped) + "°)" : name;
        }
    }

    public static final class Speed extends TextHud {
        private double speed;
        public Speed() { super("speed", "Speed", "How fast you are moving, in blocks per second.", false, 0.0, 0.42); }
        @Override protected String label() { return "Speed"; }
        @Override public void onTick() {
            var p = mc.player;
            if (p == null) { speed = 0; return; }
            double dx = p.getX() - p.xo, dz = p.getZ() - p.zo;
            speed = Math.sqrt(dx * dx + dz * dz) * 20;
        }
        @Override protected String value(boolean editing) { return String.format(Locale.ROOT, "%.2f m/s", speed); }
    }

    public static final class Clock extends TextHud {
        private final ModeSetting format = add(new ModeSetting("format", "Format", "24 Hour", "24 Hour", "12 Hour"));
        private static final DateTimeFormatter H24 = DateTimeFormatter.ofPattern("HH:mm");
        private static final DateTimeFormatter H12 = DateTimeFormatter.ofPattern("h:mm a", Locale.ROOT);
        public Clock() { super("clock", "Clock", "Your computer's local time.", false, 0.0, 0.49); }
        @Override protected String label() { return "Time"; }
        @Override protected String value(boolean editing) { return LocalTime.now().format(format.is("12 Hour") ? H12 : H24); }
    }

    public static final class Memory extends TextHud {
        public Memory() { super("memory", "Memory", "How much RAM the game is using.", false, 0.0, 0.56); }
        @Override protected String label() { return "Memory"; }
        @Override protected String value(boolean editing) {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) >> 20;
            return used + " / " + (r.maxMemory() >> 20) + " MB";
        }
    }

    public static final class Server extends TextHud {
        public Server() { super("server", "Server Address", "The server you are playing on.", false, 0.0, 0.63); }
        @Override protected String label() { return "Server"; }
        @Override protected String value(boolean editing) {
            var server = mc.getCurrentServer();
            if (server != null) return server.ip;
            return mc.hasSingleplayerServer() ? "Singleplayer" : editing ? "play.example.net" : "-";
        }
    }

    public static final class Reach extends TextHud {
        public Reach() { super("reach", "Reach", "Distance of your last hit.", false, 0.0, 0.70); }
        @Override protected String label() { return "Reach"; }
        @Override protected String value(boolean editing) {
            double r = Combat.reach();
            if (r < 0) return editing ? "3.00 blocks" : "-";
            return String.format(Locale.ROOT, "%.2f blocks", r);
        }
    }

    public static final class Combo extends TextHud {
        public Combo() { super("combo", "Combo", "Hits in a row without getting hit back.", false, 0.0, 0.77); }
        @Override protected String label() { return "Combo"; }
        @Override protected String value(boolean editing) {
            int c = Combat.combo();
            return c == 0 && editing ? "3 hits" : c + (c == 1 ? " hit" : " hits");
        }
    }
}
