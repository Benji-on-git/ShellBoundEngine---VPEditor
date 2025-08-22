package com.daddyzilla.sbengine.sbcore.services.sbcolor.colors;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorConverter;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextStyleFormatting;

/* -------------------------------------------------------------
 * SBGradientGenerator
 * -------------------------------------------------------------
 * Purpose:
 *   Generate per-character gradient styling for text using
 *   engine-native color types (ColorObject) and palette/hex inputs.
 *
 * Deps:
 *   - ColorObject / ColorConverter (systemcolor primitives)
 *   - SBColorTranslator for palette/hex resolution
 *   - SBStyle / SBComponent for styled runs
 *
 * Capabilities:
 *   - applyGradient(text, List<ColorObject>): multi-stop gradient
 *   - applyGradientKeys(text, List<String>): same, but accepts palette keys/hex
 *   - generate(text, startKey, endKey, baseStyle): simple 2-stop gradient
 *
 * Notes:
 *   - Emits hex as "#rrggbb" to fit SBStyle.color(...)
 *   - Clamps indices; if fewer than 2 stops, uses the single color
 *   - Interpolation is straight alpha; swap to OKLab later if needed
 * ------------------------------------------------------------- */
public final class SBGradientGenerator {

    private SBGradientGenerator() {}

    /**
     * Applies a gradient across the given text using a list of ColorObject stops.
     * If fewer than 2 stops are provided, the single color is used for all chars.
     */
    public static List<TextElement> applyGradient(String text, List<ColorObject> colors) {
        List<TextElement> result = new ArrayList<>();
        if (text == null) return result;

        int length = text.length();
        if (length == 0) return result;

        if (colors == null || colors.isEmpty()) {
            // fallback to white
            return solidFill(text, ColorObject.WHITE);
        }
        if (colors.size() == 1) {
            return solidFill(text, colors.get(0));
        }

        int segments = colors.size() - 1;

        for (int i = 0; i < length; i++) {
            float progress = (float) i / Math.max(1, length - 1);
            float segPos = progress * segments;
            int idx = Math.min(Math.max((int) segPos, 0), segments - 1);
            float localT = segPos - idx;

            ColorObject start = colors.get(idx);
            ColorObject end   = colors.get(idx + 1);
            ColorObject blended = start.lerp(end, localT);

            String hex = ColorConverter.toHexRgb(blended.toArgb()).toLowerCase();
            TextStyleFormatting style = new TextStyleFormatting().color(hex);
            result.add(new TextElement(String.valueOf(text.charAt(i)), style));
        }

        return result;
    }

    /**
     * Convenience: same as applyGradient(...) but accepts palette keys or hex strings.
     * Each entry can be "#RGB", "#RRGGBB", "#AARRGGBB", or a palette key.
     */
    public static List<TextElement> applyGradientKeys(String text, List<String> colorKeysOrHex) {
        List<ColorObject> stops = new ArrayList<>();
        if (colorKeysOrHex != null) {
            for (String key : colorKeysOrHex) {
                stops.add(SBColorTranslator.parseColor(key));
            }
        }
        return applyGradient(text, stops);
    }

    /**
     * Generates a simple two-stop gradient between start and end (palette keys or hex),
     * applying the result on top of the provided base style.
     */
    public static List<TextElement> generate(String text, String startKey, String endKey, TextStyleFormatting baseStyle) {
        List<TextElement> out = new ArrayList<>();
        if (text == null) return out;

        int length = text.length();
        if (length == 0) return out;

        ColorObject start = SBColorTranslator.parseColor(startKey);
        ColorObject end   = SBColorTranslator.parseColor(endKey);

        for (int i = 0; i < length; i++) {
            float t = (float) i / Math.max(1, length - 1);
            ColorObject blended = start.lerp(end, t);
            String hex = ColorConverter.toHexRgb(blended.toArgb()).toLowerCase();

            TextStyleFormatting styled = (baseStyle == null ? new TextStyleFormatting() : baseStyle.copy()).color(hex);
            out.add(new TextElement(String.valueOf(text.charAt(i)), styled));
        }
        return out;
    }

    // ---------- helpers ----------

    private static List<TextElement> solidFill(String text, ColorObject color) {
        List<TextElement> out = new ArrayList<>(text.length());
        String hex = ColorConverter.toHexRgb(color.toArgb()).toLowerCase();
        for (int i = 0; i < text.length(); i++) {
            out.add(new TextElement(String.valueOf(text.charAt(i)), new TextStyleFormatting().color(hex)));
        }
        return out;
    }
}
