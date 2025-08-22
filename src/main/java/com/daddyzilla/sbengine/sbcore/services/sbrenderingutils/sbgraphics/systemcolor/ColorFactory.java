package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor;

/**
 * ColorFactory — ergonomic, stateless constructors for ColorObject.
 *
 * Scope:
 * - Intentful named creators (transparent(), black(), fromHex(...), etc.)
 * - Delegates color-space conversions to ColorConverter.
 * - No math/blending here (those live on ColorObject/ColorUtil).
 *
 * This class exists to make call sites readable and to centralize construction.
 */
public final class ColorFactory {

    private ColorFactory() { /* no instances */ }

    /* -------------------------------------------------------------
     * Named constants
     * ------------------------------------------------------------- */

    public static ColorObject transparent() { return ColorObject.TRANSPARENT; }
    public static ColorObject black()       { return ColorObject.BLACK; }
    public static ColorObject white()       { return ColorObject.WHITE; }
    public static ColorObject red()         { return ColorObject.RED; }
    public static ColorObject green()       { return ColorObject.GREEN; }
    public static ColorObject blue()        { return ColorObject.BLUE; }
    public static ColorObject yellow()      { return ColorObject.YELLOW; }
    public static ColorObject gray()        { return ColorObject.GRAY; }
    public static ColorObject darkGray()    { return ColorObject.DARK_GRAY; }
    public static ColorObject lightGray()   { return ColorObject.LIGHT_GRAY; }
    public static ColorObject cyan()        { return ColorObject.CYAN; }
    public static ColorObject magenta()     { return ColorObject.MAGENTA; }

    /* -------------------------------------------------------------
     * Packed / channel factories
     * ------------------------------------------------------------- */

    /** Create from packed ARGB (0xAARRGGBB). */
    public static ColorObject fromArgb(int argb) {
        return ColorObject.argb(argb);
    }

    /** Create opaque RGB from 8-bit channels. */
    public static ColorObject fromRgb(int r, int g, int b) {
        return ColorObject.rgb(r, g, b);
    }

    /** Create RGBA from 8-bit channels (alpha last). */
    public static ColorObject fromRgba(int r, int g, int b, int a) {
        return ColorObject.rgba(r, g, b, a);
    }

    /* -------------------------------------------------------------
     * Normalized & color-space helpers
     * ------------------------------------------------------------- */

    /** Create opaque color from normalized floats in [0..1]. */
    public static ColorObject fromNormalized(float r, float g, float b) {
        return ColorObject.fromNormalized(r, g, b);
    }

    /** Create color from normalized floats in [0..1] with explicit alpha. */
    public static ColorObject fromNormalized(float r, float g, float b, float a) {
        return ColorObject.fromNormalized(r, g, b, a);
    }

    /** Create from HSV (h:0..360, s:0..1, v:0..1) with alpha 0..255. */
    public static ColorObject fromHsv(float h, float s, float v, int a) {
        return ColorObject.fromHSV(h, s, v, a);
    }

    /** Create from CSS-like hex strings: "#RRGGBB", "#AARRGGBB", "RRGGBB", "AARRGGBB". */
    public static ColorObject fromHex(String hex) {
        int argb = ColorConverter.parseHexToArgb(hex);
        return ColorObject.argb(argb);
    }
}
