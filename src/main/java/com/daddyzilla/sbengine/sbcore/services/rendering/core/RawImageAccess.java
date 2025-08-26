package com.daddyzilla.sbengine.sbcore.services.rendering.core;

/** Zero-reflection accessors for SBRawImage. */
public final class RawImageAccess {
    private RawImageAccess() {}

    public static int   width(RawImage img)  { return img.getWidth(); }
    public static int   height(RawImage img) { return img.getHeight(); }
    public static int[] pixels(RawImage img) { return img.getPixels(); } // <-- use getPixels()

    public static int   stride(RawImage img) { return img.getWidth(); }
    public static int   index(RawImage img, int x, int y) { return y * img.getWidth() + x; }

    public static int   get(RawImage img, int x, int y) { return img.getPixel(x, y); }
    public static void  set(RawImage img, int x, int y, int argb) { img.setPixel(x, y, argb); }

    public static void  fill(RawImage img, int argb) { img.fill(argb); }
    public static void  clear(RawImage img) { img.clear(); }

    public static void  blit(RawImage src, RawImage dst, int dx, int dy) { dst.blit(src, dx, dy); }

    public static RawImage wrap(int w, int h, int[] px)    { return RawImage.wrap(w, h, px); }
    public static RawImage fromARGB(int w, int h, int[] px){ return RawImage.fromARGB(w, h, px); }
}
