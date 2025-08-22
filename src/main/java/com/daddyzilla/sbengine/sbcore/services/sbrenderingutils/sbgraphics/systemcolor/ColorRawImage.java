package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor;

/**
 * Represents a raw pixel image stored as an ARGB integer array.
 */
public class ColorRawImage {
    private final int width;
    private final int height;
    private final int[] pixels;

    /**
     * Creates a blank image with the given dimensions.
     *
     * @param width  image width in pixels
     * @param height image height in pixels
     */
    public ColorRawImage(int width, int height) {
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
    }

    /** Width of the image in pixels. */
    public int getWidth() {
        return width;
    }

    /** Height of the image in pixels. */
    public int getHeight() {
        return height;
    }

    /**
     * Sets a pixel’s ARGB color value.
     *
     * @param x    X coordinate
     * @param y    Y coordinate
     * @param argb Packed int color (0xAARRGGBB)
     */
    public void setPixel(int x, int y, int argb) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            pixels[y * width + x] = argb;
        }
    }

    /**
     * Gets the ARGB color value of a pixel.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @return Packed int color (0xAARRGGBB)
     */
    public int getPixel(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return pixels[y * width + x];
        }
        return 0x00000000; // transparent black
    }

    /**
     * Returns a direct reference to the raw pixel array.
     *
     * @return ARGB pixel array in row-major order
     */
    public int[] getPixels() {
        return pixels;
    }
}
