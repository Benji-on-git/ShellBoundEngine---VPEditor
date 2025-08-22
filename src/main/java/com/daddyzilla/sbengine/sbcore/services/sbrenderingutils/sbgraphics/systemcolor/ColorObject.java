package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor;

import java.util.Objects;

/**
 * ColorObject — small immutable ARGB value object for rendering code.
 *
 * - Stores color in 0xAARRGGBB.
 * - Easy creation: ColorObject.argb(...), rgb(...), rgba(...), fromNormalized(...).
 * - Utilities: withAlpha(), withOpacity(), withTint(), lerp(), blendOver(), toPremultipliedARGB().
 * - Quick accessors in both 0..255 and 0..1 ranges.
 *
 * Heavy color space math (RGB<->HSV/HSL/etc.) and parsing/formatting live in ColorConverter.
 * Keep generic clamps and math helpers in ColorConverter/ColorUtil; this class delegates where helpful.
 */
public final class ColorObject {

    private final int argb; // 0xAARRGGBB

    private ColorObject(int argb) {
        this.argb = argb;
    }

    /* -------------------------------------------------------------
     * Static factories
     * ------------------------------------------------------------- */

    /** Create from packed ARGB (0xAARRGGBB). */
    public static ColorObject argb(int argb) {
        return new ColorObject(argb);
    }

    /** Create from 8-bit channels (alpha last). */
    public static ColorObject rgba(int r, int g, int b, int a) {
        return new ColorObject(((a & 0xFF) << 24)
                             | ((r & 0xFF) << 16)
                             | ((g & 0xFF) << 8)
                             |  (b & 0xFF));
    }

    /** Create opaque color from 8-bit channels. */
    public static ColorObject rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    /** Create from normalized floats in [0..1] with explicit alpha. */
    public static ColorObject fromNormalized(float r, float g, float b, float a) {
        int ri = (int) Math.round(ColorConverter.clamp01(r) * 255.0);
        int gi = (int) Math.round(ColorConverter.clamp01(g) * 255.0);
        int bi = (int) Math.round(ColorConverter.clamp01(b) * 255.0);
        int ai = (int) Math.round(ColorConverter.clamp01(a) * 255.0);
        return rgba(ri, gi, bi, ai);
    }

    /** Create from normalized floats in [0..1] (opaque). */
    public static ColorObject fromNormalized(float r, float g, float b) {
        return fromNormalized(r, g, b, 1.0f);
    }

    /** Create from HSV (h:0..360, s:0..1, v:0..1), with alpha in [0..255]. */
    public static ColorObject fromHSV(float h, float s, float v, int a) {
        int[] rgb = ColorConverter.hsvToRgb(h, s, v);
        return rgba(rgb[0], rgb[1], rgb[2], a);
    }

    /* -------------------------------------------------------------
     * Constants
     * ------------------------------------------------------------- */

    public static final ColorObject TRANSPARENT = argb(0x00000000);
    public static final ColorObject BLACK       = argb(0xFF000000);
    public static final ColorObject WHITE       = argb(0xFFFFFFFF);
    public static final ColorObject RED         = argb(0xFFFF0000);
    public static final ColorObject GREEN       = argb(0xFF00FF00);
    public static final ColorObject BLUE        = argb(0xFF0000FF);
    public static final ColorObject YELLOW      = argb(0xFFFFFF00);
    public static final ColorObject GRAY        = argb(0xFF808080);
    public static final ColorObject DARK_GRAY   = argb(0xFF404040);
    public static final ColorObject LIGHT_GRAY  = argb(0xFFC0C0C0);
    public static final ColorObject CYAN        = argb(0xFF00FFFF);
    public static final ColorObject MAGENTA     = argb(0xFFFF00FF);

    /* -------------------------------------------------------------
     * Accessors
     * ------------------------------------------------------------- */

    /** Packed 0xAARRGGBB. */
    public int toArgb() { return argb; }

    /** Back-compat alias for code that used color.argb() to get the packed int. */
    public int argb() { return argb; }

    public int a() { return (argb >>> 24) & 0xFF; }
    public int r() { return (argb >>> 16) & 0xFF; }
    public int g() { return (argb >>> 8) & 0xFF; }
    public int b() { return  argb         & 0xFF; }

    public float af() { return a() / 255f; }
    public float rf() { return r() / 255f; }
    public float gf() { return g() / 255f; }
    public float bf() { return b() / 255f; }

    /** HSV as [h (0..360), s (0..1), v (0..1)]. */
    public float[] toHSV() {
        return ColorConverter.rgbToHsv(r(), g(), b());
    }

    /* -------------------------------------------------------------
     * Derivations / Ops (return new ColorObject)
     * ------------------------------------------------------------- */

    /** Replace alpha (0..255). */
    public ColorObject withAlpha(int alpha) {
        alpha = ColorConverter.clamp255(alpha);
        return argb((alpha << 24) | (argb & 0x00FFFFFF));
    }

    /** Replace alpha from normalized opacity [0..1]. */
    public ColorObject withOpacity(float opacity) {
        return withAlpha((int)Math.round(ColorConverter.clamp01(opacity) * 255.0));
    }

    /** Multiply channels by a tint (packed ARGB). Alpha multiplies too. */
    public ColorObject withTint(int tintArgb) {
        int ta = (tintArgb >>> 24) & 0xFF;
        int tr = (tintArgb >>> 16) & 0xFF;
        int tg = (tintArgb >>> 8)  & 0xFF;
        int tb =  tintArgb         & 0xFF;

        int na = (a() * ta + 127) / 255;
        int nr = (r() * tr + 127) / 255;
        int ng = (g() * tg + 127) / 255;
        int nb = (b() * tb + 127) / 255;
        return rgba(nr, ng, nb, na);
    }

    /** Linear interpolate between this and other by t in [0..1]. */
    public ColorObject lerp(ColorObject other, float t) {
        t = ColorConverter.clamp01(t);
        int na = (int) Math.round(a() + (other.a() - a()) * t);
        int nr = (int) Math.round(r() + (other.r() - r()) * t);
        int ng = (int) Math.round(g() + (other.g() - g()) * t);
        int nb = (int) Math.round(b() + (other.b() - b()) * t);
        return rgba(nr, ng, nb, na);
    }

    /**
     * Porter-Duff "source over" (this over dst). Assumes straight alpha.
     * Result = this ⊕ dst.
     */
    public ColorObject blendOver(ColorObject dst) {
        float sa = af(), da = dst.af();
        float outA = sa + da * (1f - sa);
        if (outA <= 0f) return TRANSPARENT;

        float sr = rf(), sg = gf(), sb = bf();
        float dr = dst.rf(), dg = dst.gf(), db = dst.bf();

        float outR = (sr * sa + dr * da * (1f - sa)) / outA;
        float outG = (sg * sa + dg * da * (1f - sa)) / outA;
        float outB = (sb * sa + db * da * (1f - sa)) / outA;

        return fromNormalized(outR, outG, outB, outA);
    }

    /** Premultiplies RGB by A (useful for some blend paths). */
    public int toPremultipliedARGB() {
        int alpha = a();
        int rr = (r() * alpha + 127) / 255;
        int gg = (g() * alpha + 127) / 255;
        int bb = (b() * alpha + 127) / 255;
        return ((alpha & 0xFF) << 24) | ((rr & 0xFF) << 16) | ((gg & 0xFF) << 8) | (bb & 0xFF);
    }

    /* -------------------------------------------------------------
     * Object basics
     * ------------------------------------------------------------- */

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ColorObject)) return false;
        return this.argb == ((ColorObject) o).argb;
    }

    @Override public int hashCode() {
        return Objects.hash(argb);
    }

    @Override public String toString() {
        return String.format("ColorObject(#%08X)", argb);
    }
}
