package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core;

/** Zero-reflection accessors for SBRawImage. */
public final class SBRawImageAccess {
    private SBRawImageAccess() {}

    public static int   width(SBRawImage img)  { return img.getWidth(); }
    public static int   height(SBRawImage img) { return img.getHeight(); }
    public static int[] pixels(SBRawImage img) { return img.getPixels(); } // <-- use getPixels()

    public static int   stride(SBRawImage img) { return img.getWidth(); }
    public static int   index(SBRawImage img, int x, int y) { return y * img.getWidth() + x; }

    public static int   get(SBRawImage img, int x, int y) { return img.getPixel(x, y); }
    public static void  set(SBRawImage img, int x, int y, int argb) { img.setPixel(x, y, argb); }

    public static void  fill(SBRawImage img, int argb) { img.fill(argb); }
    public static void  clear(SBRawImage img) { img.clear(); }

    public static void  blit(SBRawImage src, SBRawImage dst, int dx, int dy) { dst.blit(src, dx, dy); }

    public static SBRawImage wrap(int w, int h, int[] px)    { return SBRawImage.wrap(w, h, px); }
    public static SBRawImage fromARGB(int w, int h, int[] px){ return SBRawImage.fromARGB(w, h, px); }
}
