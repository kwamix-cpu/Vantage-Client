package com.kwamix.vantage.ui;

import com.kwamix.vantage.VantageClient;

/** Colors for every Vantage screen, derived from Client Settings. All values are ARGB. */
public final class Theme {
    private Theme() {}

    private static String mode() { return VantageClient.settings().theme.get(); }
    private static boolean light() { return mode().equals("Light"); }

    public static int accent() { return VantageClient.settings().accent.get(); }
    public static int accentDim() { return withAlpha(accent(), 0x55); }
    /** The violet that accent gradients fade into. */
    public static int accent2() { return 0xFF8B5CF6; }
    public static int good() { return 0xFF22C55E; }
    public static int warn() { return 0xFFF59E0B; }

    public static int overlay() { return light() ? 0x60FFFFFF : 0x90000000; }

    public static int window() {
        return switch (mode()) {
            case "Midnight" -> 0xF60A0C14;
            case "Light" -> 0xF6F3F4F7;
            default -> 0xF6151C26;
        };
    }

    public static int sidebar() {
        return switch (mode()) {
            case "Midnight" -> 0xF606070C;
            case "Light" -> 0xF6E4E6EC;
            default -> 0xF6111720;
        };
    }

    public static int card() {
        return switch (mode()) {
            case "Midnight" -> 0xFF12151F;
            case "Light" -> 0xFFFFFFFF;
            default -> 0xFF1B2531;
        };
    }

    public static int cardHover() { return light() ? 0xFFF0F2F8 : 0xFF23303D; }
    public static int border() { return light() ? 0xFFD0D4DE : 0xFF2A3644; }
    public static int text() { return light() ? 0xFF1A1D26 : 0xFFE8EBF0; }
    public static int subtext() { return light() ? 0xFF6B7080 : 0xFF7C8794; }
    public static int track() { return light() ? 0xFFD5D9E2 : 0xFF3B4858; }

    /** Slightly raised surface used for the search box, chips and the active sidebar item. */
    public static int raised() { return light() ? 0xFFE9ECF2 : 0xFF202B38; }

    public static int hudBackground() {
        int alpha = (int) Math.round(VantageClient.settings().hudOpacity.get() * 255);
        return (alpha << 24);
    }

    public static int withAlpha(int color, int alpha) { return (alpha << 24) | (color & 0x00FFFFFF); }

    /** Linear blend between two ARGB colors, t in 0..1. */
    public static int blend(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int aa = a >>> 24, ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255;
        int ba = b >>> 24, br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255;
        return (int) (aa + (ba - aa) * t) << 24 | (int) (ar + (br - ar) * t) << 16
                | (int) (ag + (bg - ag) * t) << 8 | (int) (ab + (bb - ab) * t);
    }
}
