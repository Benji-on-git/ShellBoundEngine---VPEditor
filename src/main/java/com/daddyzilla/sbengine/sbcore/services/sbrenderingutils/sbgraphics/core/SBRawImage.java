package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * Lightweight raw pixel image (ARGB int per pixel).
 * Headless core: no AWT/BufferedImage, no java.util.*, no fallbacks.
 */
public final class SBRawImage {

    private final int width;
    private final int height;
    private final int[] pixels; // ARGB, row-major

    // ----- Constructors -----
    /** Creates a blank (transparent) image. */
    public SBRawImage(int width, int height) {
        validateSize(width, height);
        int area = safeArea(width, height);
        this.width = width;
        this.height = height;
        this.pixels = new int[area];
    }

    /** Creates an image filled with a color (0xAARRGGBB). */
    public SBRawImage(int width, int height, int fillColor) {
        validateSize(width, height);
        int area = safeArea(width, height);
        this.width = width;
        this.height = height;
        this.pixels = new int[area];
        fill(fillColor);
    }

    /** Internal constructor used by factories. */
    private SBRawImage(int width, int height, int[] pixels, boolean noCopy) {
        validateSize(width, height);
        int area = safeArea(width, height);
        this.width = width;
        this.height = height;
        if (noCopy) {
            if (pixels == null || pixels.length < area) {
                throw new IllegalArgumentException("pixels buffer too small: " +
                        (pixels == null ? "null" : pixels.length) + " < " + area);
            }
            this.pixels = pixels;
        } else {
            this.pixels = new int[area];
            System.arraycopy(pixels, 0, this.pixels, 0, area);
        }
    }

    private static void validateSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width/height must be > 0, got " + width + "x" + height);
        }
    }

    /** Returns width*height as an int, after checking for 32-bit overflow. */
    private static int safeArea(int width, int height) {
        long area = (long) width * (long) height;
        if (area > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Image too large: " + width + "x" + height + " (area=" + area + ")");
        }
        return (int) area;
    }

    // ----- Standard factories (for zero-reflection backends) -----
    /** Wrap an existing ARGB buffer without copying. Length must be width*height. */
    public static SBRawImage wrap(int width, int height, int[] pixels) {
        requireArray(width, height, pixels);
        return new SBRawImage(width, height, pixels, true);
    }

    /** Copy from an existing ARGB buffer. Length must be width*height. */
    public static SBRawImage fromARGB(int width, int height, int[] pixels) {
        requireArray(width, height, pixels);
        return new SBRawImage(width, height, pixels, false);
    }

    private static void requireArray(int width, int height, int[] pixels) {
        validateSize(width, height);
        if (pixels == null) throw new IllegalArgumentException("pixels == null");
        int need = safeArea(width, height);
        if (pixels.length < need) {
            throw new IllegalArgumentException("pixels length (" + pixels.length + ") < " + need);
        }
    }

    // ----- Basics -----
    public SBGraphics2D createGraphics() { return new SBGraphics2D(this); }
    public int getWidth()  { return width; }
    public int getHeight() { return height; }
    /** Direct reference (mutable). Use with care. */
    public int[] getPixels() { return pixels; }

    // ----- Pixel ops -----
    public int getPixel(int x, int y) {
        if ((x | y) < 0 || x >= width || y >= height) return 0;
        return pixels[y * width + x];
    }

    public void setPixel(int x, int y, int argb) {
        if ((x | y) < 0 || x >= width || y >= height) return;
        pixels[y * width + x] = argb;
    }

    public void fill(int argb) {
        for (int i = 0, n = pixels.length; i < n; i++) pixels[i] = argb;
    }

    public void clear() {
        for (int i = 0, n = pixels.length; i < n; i++) pixels[i] = 0;
    }

    /** Replace entire buffer contents from src (length must be width*height). */
    public void setPixels(int[] src) {
        int need = safeArea(width, height);
        if (src == null || src.length < need) {
            throw new IllegalArgumentException("src length (" + (src == null ? -1 : src.length) + ") < " + need);
        }
        System.arraycopy(src, 0, this.pixels, 0, need);
    }

    // ----- Bulk ops -----
    /** Fast copy from another SBRawImage (same dimensions required). */
    public void copyFrom(SBRawImage src) {
        if (src.width != width || src.height != height) {
            throw new IllegalArgumentException("Source size mismatch: " + src.width + "x" + src.height +
                                               " vs " + width + "x" + height);
        }
        System.arraycopy(src.pixels, 0, this.pixels, 0, this.pixels.length);
    }

    /** Deep copy. */
    public SBRawImage cloneImage() {
        return new SBRawImage(width, height, this.pixels, false);
    }

    /** Blit src at (dx,dy) with overwrite (no blending), clipped to dest. */
    public void blit(SBRawImage src, int dx, int dy) {
        int sw = src.width, sh = src.height;
        int x0 = Math.max(0, dx), y0 = Math.max(0, dy);
        int x1 = Math.min(width, dx + sw), y1 = Math.min(height, dy + sh);
        if (x0 >= x1 || y0 >= y1) return;

        int sx0 = x0 - dx;
        for (int y = y0; y < y1; y++) {
            int sy = y - dy;
            int dstOff = y * width + x0;
            int srcOff = sy * sw + sx0;
            System.arraycopy(src.pixels, srcOff, this.pixels, dstOff, x1 - x0);
        }
    }
}
