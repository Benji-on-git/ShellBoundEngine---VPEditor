package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;

/**
 * Lightweight raw pixel image (ARGB int per pixel).
 * Canonical replacement for BufferedImage inside SBEngine’s rendering path.
 */
public final class SBRawImage {

    private final int width;
    private final int height;
    private final int[] pixels; // ARGB, row-major

    // ===== Constructors =====

    /** Creates a blank image (transparent). */
    public SBRawImage(int width, int height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("width/height must be > 0");
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
    }

    /** Creates an image filled with a color (0xAARRGGBB). */
    public SBRawImage(int width, int height, int fillColor) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("width/height must be > 0");
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
        fill(fillColor);
    }

    /** Internal ctor for wrapping an existing pixel array (length must be width*height). */
    private SBRawImage(int width, int height, int[] pixels, boolean noCopy) {
        this.width = width;
        this.height = height;
        this.pixels = noCopy ? pixels : Arrays.copyOf(pixels, pixels.length);
    }

    /** Create a drawing context bound to this image. */
    public SBGraphics2D createGraphics() {
        return new SBGraphics2D(this);
    }

    // ===== Basic getters =====

    public int getWidth()  { return width; }
    public int getHeight() { return height; }

    /** Direct reference (mutable). Use with care. */
    public int[] getPixels() { return pixels; }

    // ===== Pixel ops =====

    public int getPixel(int x, int y) {
        if ((x | y) < 0 || x >= width || y >= height) return 0x00000000;
        return pixels[y * width + x];
    }

    public void setPixel(int x, int y, int argb) {
        if ((x | y) < 0 || x >= width || y >= height) return;
        pixels[y * width + x] = argb;
    }

    public void fill(int argb) {
        Arrays.fill(pixels, argb);
    }

    public void clear() {
        Arrays.fill(pixels, 0x00000000); // transparent
    }

    // ===== Bulk ops / convenience =====

    /** Fast copy from another SBRawImage (same dimensions required). */
    public void copyFrom(SBRawImage src) {
        if (src.width != width || src.height != height) {
            throw new IllegalArgumentException("Source size mismatch");
        }
        System.arraycopy(src.pixels, 0, this.pixels, 0, this.pixels.length);
    }

    /** Create a deep copy of this image. */
    public SBRawImage cloneImage() {
        return new SBRawImage(width, height, pixels, false);
    }

    /** Blit a source image at (dx, dy) with simple overwrite (no blending). */
    public void blit(SBRawImage src, int dx, int dy) {
        int sw = src.width, sh = src.height;
        int x0 = Math.max(0, dx);
        int y0 = Math.max(0, dy);
        int x1 = Math.min(width, dx + sw);
        int y1 = Math.min(height, dy + sh);
        if (x0 >= x1 || y0 >= y1) return;

        int sx0 = x0 - dx;
        for (int y = y0; y < y1; y++) {
            int sy = (y - dy);
            int dstOff = y * width + x0;
            int srcOff = sy * sw + sx0;
            System.arraycopy(src.pixels, srcOff, this.pixels, dstOff, x1 - x0);
        }
    }

    // ===== Interop with AWT (useful during transition) =====

    /** Build from a TYPE_INT_ARGB BufferedImage (fast path). Falls back to per-pixel copy otherwise. */
    public static SBRawImage fromBufferedImage(BufferedImage bi) {
        int w = bi.getWidth();
        int h = bi.getHeight();

        if (bi.getType() == BufferedImage.TYPE_INT_ARGB) {
            int[] data = ((DataBufferInt) bi.getRaster().getDataBuffer()).getData();
            // Copy so we own the array
            return new SBRawImage(w, h, data, false);
        }

        // Fallback: convert via draw
        BufferedImage argb = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        argb.getGraphics().drawImage(bi, 0, 0, null);
        int[] data = ((DataBufferInt) argb.getRaster().getDataBuffer()).getData();
        return new SBRawImage(w, h, data, false);
    }

    /** Create a TYPE_INT_ARGB BufferedImage view (copies pixel data). */
    public BufferedImage toBufferedImage() {
        BufferedImage bi = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int[] data = ((DataBufferInt) bi.getRaster().getDataBuffer()).getData();
        System.arraycopy(this.pixels, 0, data, 0, data.length);
        return bi;
    }
}
