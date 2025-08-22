/**
 * ============================================================
 *  SBEngine – ColorAlphaUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides static utility methods for working with ARGB colors
 *  and opacity values. Encapsulates clamping, alpha checks, and
 *  range safety in a central helper class.
 *
 *  What it defines
 *  ---------------
 *  • {@link #clampOpacity(float)}  
 *    Clamps a floating-point opacity value to the safe range [0.0, 1.0].
 *
 *  • {@link #clamp8(int)}  
 *    Clamps an integer channel value to the safe range [0, 255].
 *
 *  • {@link #hasAlpha(int)}  
 *    Returns {@code true} if the ARGB color has a non-zero alpha
 *    channel (i.e. not fully transparent).
 *
 *  Usage
 *  -----
 *    float alpha = ColorAlphaUtils.clampOpacity(userAlpha);
 *    int r = ColorAlphaUtils.clamp8(rawR);
 *    boolean opaque = ColorAlphaUtils.hasAlpha(0xFF112233);
 *
 *  Rationale
 *  ---------
 *  Keeps low-level color and alpha handling consistent across the
 *  engine. Prevents out-of-range values from propagating into
 *  rendering code, and provides a single point for ARGB alpha
 *  checks used by drawing and blending routines.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

public final class ColorAlphaUtils {
    private ColorAlphaUtils(){}

    public static float clampOpacity(float a){ return Math.max(0f, Math.min(1f, a)); }
    public static int clamp8(int v){ return (v<0)?0:((v>255)?255:v); }
    public static boolean hasAlpha(int argb){ return (argb>>>24)!=0; }
}
