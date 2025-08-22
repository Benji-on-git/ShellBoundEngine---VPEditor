package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

public final class ColorAlphaUtils {
    private ColorAlphaUtils(){}

    public static float clampOpacity(float a){ return Math.max(0f, Math.min(1f, a)); }
    public static int clamp8(int v){ return (v<0)?0:((v>255)?255:v); }
    public static boolean hasAlpha(int argb){ return (argb>>>24)!=0; }
}
