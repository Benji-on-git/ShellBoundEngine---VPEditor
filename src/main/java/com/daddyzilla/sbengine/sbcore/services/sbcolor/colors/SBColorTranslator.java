package com.daddyzilla.sbengine.sbcore.services.sbcolor.colors;

import java.awt.Color;

/**
 * Utility class for resolving color keys (palette or hex) into usable formats.
 */
public class SBColorTranslator {

    public static String translateToHex(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "#ffffff";
        }

        String normalized = input.trim().toUpperCase();

        if (normalized.startsWith("#") && normalized.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$")) {
            return normalized;
        }

        String resolved = SBPaletteManager.getInstance().resolve(normalized);
        return resolved != null ? resolved : "#ffffff";
    }

    public static Color parseColor(String hexOrNamed) {
        String hex = translateToHex(hexOrNamed);
        try {
            return Color.decode(hex);
        } catch (Exception e) {
            return Color.WHITE;
        }
    }

    /**
     * Parses a direct hex string into Color.
     */
    public static Color parseHexToColor(String hex) {
        try {
            return Color.decode(hex);
        } catch (Exception e) {
            return Color.WHITE;
        }
    }

    public static String interpolateHex(Color start, Color end, float ratio) {
        int r = (int) (start.getRed() + (end.getRed() - start.getRed()) * ratio);
        int g = (int) (start.getGreen() + (end.getGreen() - start.getGreen()) * ratio);
        int b = (int) (start.getBlue() + (end.getBlue() - start.getBlue()) * ratio);
        return String.format("#%02x%02x%02x", r, g, b);
    }

    public static boolean isValidHex(String hex) {
        return hex != null && hex.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$");
    }
}
