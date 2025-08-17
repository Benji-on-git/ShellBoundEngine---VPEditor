package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.color;

import java.util.Objects;

/**
 * SBColor — small immutable ARGB value object for rendering code.
 *
 * - Stores color in 0xAARRGGBB.
 * - Easy creation: SBColor.argb(...), rgb(...), rgba(...), fromNormalized(...).
 * - Utilities: withAlpha(), withTint(), lerp(), blendOver(), premultiply().
 * - Quick accessors in both 0..255 and 0..1 ranges.
 *
 * Keep heavy math (RGB<->HSV, etc.) in SBColorUtils. SBColor exposes convenience
 * methods that delegate to it where helpful.
 */
public final class SBColor {
    

    private final int argb; // 0xAARRGGBB

    private SBColor(int argb) {
        this.argb = argb;
    }

    /* -------------------------------------------------------------
     * Static factories
     * ------------------------------------------------------------- */

    /** Create from packed ARGB (0xAARRGGBB). */
    public static SBColor argb(int argb) {
        return new SBColor(argb);
    }

    /** Create from 8-bit channels. Alpha first. */
    public static SBColor rgba(int r, int g, int b, int a) {
        return new SBColor(((a & 0xFF) << 24)
                         | ((r & 0xFF) << 16)
                         | ((g & 0xFF) << 8)
                         |  (b & 0xFF));
    }

    /** Create opaque color from 8-bit channels. */
    public static SBColor rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    /** Create from normalized floats in [0..1]. */
    public static SBColor fromNormalized(float r, float g, float b, float a) {
        int ri = (int) Math.round(SBColorUtils.clamp01(r) * 255.0);
        int gi = (int) Math.round(SBColorUtils.clamp01(g) * 255.0);
        int bi = (int) Math.round(SBColorUtils.clamp01(b) * 255.0);
        int ai = (int) Math.round(SBColorUtils.clamp01(a) * 255.0);
        return rgba(ri, gi, bi, ai);
    }

    /** Create from HSV (h:0..360, s:0..1, v:0..1), with alpha in [0..255]. */
    public static SBColor fromHSV(float h, float s, float v, int a) {
        int[] rgb = SBColorUtils.hsvToRgb(h, s, v);
        return rgba(rgb[0], rgb[1], rgb[2], a);
    }

    /* -------------------------------------------------------------
     * Constants
     * ------------------------------------------------------------- */

    public static final SBColor TRANSPARENT = argb(0x00000000);
    public static final SBColor BLACK       = argb(0xFF000000);
    public static final SBColor WHITE       = argb(0xFFFFFFFF);
    public static final SBColor RED         = argb(0xFFFF0000);
    public static final SBColor GREEN       = argb(0xFF00FF00);
    public static final SBColor BLUE        = argb(0xFF0000FF);
    public static final SBColor YELLOW      = argb(0xFFFFFF00);
    public static final SBColor GRAY        = argb(0xFF808080);
    public static final SBColor DARK_GRAY   = argb(0xFF404040);
    public static final SBColor LIGHT_GRAY  = argb(0xFFC0C0C0);
    public static final SBColor CYAN        = argb(0xFF00FFFF);
    public static final SBColor MAGENTA     = argb(0xFFFF00FF);

    /* -------------------------------------------------------------
     * Accessors
     * ------------------------------------------------------------- */

    /** Packed 0xAARRGGBB. */
    public int toARGB() { return argb; }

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
        return SBColorUtils.rgbToHsv(r(), g(), b());
    }

    /* -------------------------------------------------------------
     * Derivations / Ops (return new SBColor)
     * ------------------------------------------------------------- */

    /** Replace alpha (0..255). */
    public SBColor withAlpha(int alpha) {
        alpha = SBColorUtils.clamp255(alpha);
        return argb((alpha << 24) | (argb & 0x00FFFFFF));
    }

    /** Multiply channels by a tint (ARGB). Alpha multiplies too. */
    public SBColor withTint(int tintARGB) {
        int ta = (tintARGB >>> 24) & 0xFF;
        int tr = (tintARGB >>> 16) & 0xFF;
        int tg = (tintARGB >>> 8)  & 0xFF;
        int tb =  tintARGB         & 0xFF;

        int na = (a() * ta + 127) / 255;
        int nr = (r() * tr + 127) / 255;
        int ng = (g() * tg + 127) / 255;
        int nb = (b() * tb + 127) / 255;
        return rgba(nr, ng, nb, na);
    }

    /** Linear interpolate between this and other by t in [0..1]. */
    public SBColor lerp(SBColor other, float t) {
        t = SBColorUtils.clamp01(t);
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
    public SBColor blendOver(SBColor dst) {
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
        int a = a();
        int r = (r() * a + 127) / 255;
        int g = (g() * a + 127) / 255;
        int b = (b() * a + 127) / 255;
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    /** Returns the packed ARGB integer for this color. */
    public int argb() {
        return argb;
    }


    /* -------------------------------------------------------------
     * Object basics
     * ------------------------------------------------------------- */

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SBColor)) return false;
        SBColor that = (SBColor) o;
        return this.argb == that.argb;
    }

    @Override public int hashCode() {
        return Objects.hash(argb);
    }

    @Override public String toString() {
        return String.format("SBColor(#%08X)", argb);
    }
}
