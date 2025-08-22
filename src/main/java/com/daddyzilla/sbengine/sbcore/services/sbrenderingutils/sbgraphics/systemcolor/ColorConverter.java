package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor;

/**
 * Utility class for RGB <-> HSV conversion and general color math.
 */
public class ColorConverter {

    /**
     * Converts RGB components to HSV.
     * @param r Red [0-255]
     * @param g Green [0-255]
     * @param b Blue [0-255]
     * @return HSV array: [hue(0-360), saturation(0-1), value(0-1)]
     */
    public static float[] rgbToHsv(int r, int g, int b) {
        float rNorm = r / 255f;
        float gNorm = g / 255f;
        float bNorm = b / 255f;

        float max = Math.max(rNorm, Math.max(gNorm, bNorm));
        float min = Math.min(rNorm, Math.min(gNorm, bNorm));
        float delta = max - min;

        float h;
        if (delta == 0) {
            h = 0;
        } else if (max == rNorm) {
            h = 60 * (((gNorm - bNorm) / delta) % 6);
        } else if (max == gNorm) {
            h = 60 * (((bNorm - rNorm) / delta) + 2);
        } else {
            h = 60 * (((rNorm - gNorm) / delta) + 4);
        }

        if (h < 0) h += 360;

        float s = (max == 0) ? 0 : delta / max;
        float v = max;

        return new float[] { h, s, v };
    }

    /**
     * Converts HSV to RGB.
     * @param h Hue [0-360]
     * @param s Saturation [0-1]
     * @param v Value [0-1]
     * @return RGB array: [r, g, b] in [0-255]
     */
    public static int[] hsvToRgb(float h, float s, float v) {
        float c = v * s;
        float x = c * (1 - Math.abs((h / 60) % 2 - 1));
        float m = v - c;

        float rPrime = 0, gPrime = 0, bPrime = 0;

        if (0 <= h && h < 60) {
            rPrime = c; gPrime = x; bPrime = 0;
        } else if (60 <= h && h < 120) {
            rPrime = x; gPrime = c; bPrime = 0;
        } else if (120 <= h && h < 180) {
            rPrime = 0; gPrime = c; bPrime = x;
        } else if (180 <= h && h < 240) {
            rPrime = 0; gPrime = x; bPrime = c;
        } else if (240 <= h && h < 300) {
            rPrime = x; gPrime = 0; bPrime = c;
        } else if (300 <= h && h < 360) {
            rPrime = c; gPrime = 0; bPrime = x;
        }

        int r = Math.round((rPrime + m) * 255);
        int g = Math.round((gPrime + m) * 255);
        int b = Math.round((bPrime + m) * 255);

        return new int[] { r, g, b };
    }

    /** Clamps a float between 0 and 1. */
    public static float clamp01(float value) {
        return Math.max(0, Math.min(1, value));
    }

    /** Clamps an int between 0 and 255. */
    public static int clamp255(int value) {
        return Math.max(0, Math.min(255, value));
    }

    /** Parse hex strings "#RRGGBB", "#AARRGGBB", "RRGGBB", or "AARRGGBB" into packed ARGB. */
    public static int parseHexToArgb(String hex) {
        if (hex == null) throw new IllegalArgumentException("hex string is null");

        String clean = hex.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        }

        if (clean.length() == 6) {
            // RRGGBB → add full alpha
            int rgb = Integer.parseUnsignedInt(clean, 16);
            return 0xFF000000 | rgb;
        } else if (clean.length() == 8) {
            // AARRGGBB
            return (int) Long.parseLong(clean, 16);
        } else {
            throw new IllegalArgumentException("Invalid hex color: " + hex);
        }
    }

    /** Returns a hex string like "#AARRGGBB". */
    public static String toHexArgb(int argb) {
        return String.format("#%08X", argb);
    }

    /** Returns a hex string like "#RRGGBB" (alpha ignored). */
    public static String toHexRgb(int argb) {
        return String.format("#%06X", argb & 0xFFFFFF);
    }
}
