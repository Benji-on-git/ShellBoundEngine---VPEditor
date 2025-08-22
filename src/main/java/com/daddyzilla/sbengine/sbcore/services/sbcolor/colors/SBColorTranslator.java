package com.daddyzilla.sbengine.sbcore.services.sbcolor.colors;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorConverter;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/* -------------------------------------------------------------
 * SBColorTranslator
 * -------------------------------------------------------------
 * Purpose:
 *   - Central utility for converting palette keys or hex strings
 *     into canonical hex or ColorObject instances.
 *   - Removes dependency on java.awt.Color by delegating to
 *     SBEngine’s own systemcolor types (ColorObject + ColorConverter).
 *
 * Capabilities:
 *   - translateToHex(): resolves palette names or hex into a
 *     normalized "#rrggbb" or "#aarrggbb" string.
 *   - parseColor(): accepts palette key or hex and returns
 *     a ColorObject (ARGB-safe).
 *   - parseHexToColor(): strict hex → ColorObject.
 *   - interpolate(): linear blend between two ColorObjects.
 *   - interpolateHex(): linear blend between two inputs and
 *     return canonical hex string.
 *   - isValidHex(): validate strings like "#RGB", "#RRGGBB",
 *     "#AARRGGBB".
 *
 * Notes:
 *   - All outputs are lowercase hex for consistency.
 *   - Alpha channel preserved in ColorObject, but
 *     interpolateHex() emits #rrggbb only (RGB).
 *   - Palette resolution delegated to SBPaletteManager.
 * ------------------------------------------------------------- */
public final class SBColorTranslator {

    private SBColorTranslator() {}

    /** Resolve an input (palette key or hex) to a canonical hex string. */
    public static String translateToHex(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "#ffffff";
        }

        String raw = input.trim();
        if (looksLikeHex(raw)) {
            String hex = normalizeHex(raw);
            return hex != null ? hex : "#ffffff";
        }

        String resolved = SBPaletteManager.getInstance().resolve(raw);
        if (resolved != null && looksLikeHex(resolved)) {
            String hex = normalizeHex(resolved);
            if (hex != null) return hex;
        }

        return "#ffffff";
    }

    /** Parse palette key or hex into a ColorObject (falls back to white). */
    public static ColorObject parseColor(String hexOrNamed) {
        String hex = translateToHex(hexOrNamed);
        try {
            int argb = ColorConverter.parseHexToArgb(hex);
            return ColorObject.argb(argb);
        } catch (IllegalArgumentException ex) {
            return ColorObject.WHITE;
        }
    }

    /** Parse direct hex string into a ColorObject. */
    public static ColorObject parseHexToColor(String hex) {
        try {
            String norm = normalizeHex(hex);
            if (norm == null) return ColorObject.WHITE;
            int argb = ColorConverter.parseHexToArgb(norm);
            return ColorObject.argb(argb);
        } catch (IllegalArgumentException ex) {
            return ColorObject.WHITE;
        }
    }

    /** Interpolate between two colors (t in [0..1]) as ColorObject. */
    public static ColorObject interpolate(ColorObject start, ColorObject end, float t) {
        return start.lerp(end, t);
    }

    /** Interpolate two inputs (palette keys or hex) and return hex "#rrggbb". */
    public static String interpolateHex(String startHexOrKey, String endHexOrKey, float t) {
        ColorObject a = parseColor(startHexOrKey);
        ColorObject b = parseColor(endHexOrKey);
        ColorObject c = a.lerp(b, ColorConverter.clamp01(t));
        return ColorConverter.toHexRgb(c.toArgb()).toLowerCase();
    }

    /** Validate hex strings (#RGB, #RRGGBB, #AARRGGBB). */
    public static boolean isValidHex(String hex) {
        return normalizeHex(hex) != null;
    }

    // ---------- helpers ----------

    private static boolean looksLikeHex(String s) {
        String x = s.startsWith("#") ? s.substring(1) : s;
        int n = x.length();
        if (n != 3 && n != 6 && n != 8) return false;
        for (int i = 0; i < n; i++) {
            char ch = x.charAt(i);
            boolean ok = (ch >= '0' && ch <= '9')
                      || (ch >= 'a' && ch <= 'f')
                      || (ch >= 'A' && ch <= 'F');
            if (!ok) return false;
        }
        return true;
    }

    /** Normalize to canonical hex for parsing (#RGB → #rrggbb). */
    private static String normalizeHex(String s) {
        if (s == null) return null;
        String x = s.trim();
        if (x.isEmpty()) return null;

        String body = x.startsWith("#") ? x.substring(1) : x;
        int n = body.length();
        if (n == 3) {
            char r = body.charAt(0), g = body.charAt(1), b = body.charAt(2);
            return ("#" + r + r + g + g + b + b).toLowerCase();
        } else if (n == 6 || n == 8) {
            return ("#" + body).toLowerCase();
        }
        return null;
    }
}
