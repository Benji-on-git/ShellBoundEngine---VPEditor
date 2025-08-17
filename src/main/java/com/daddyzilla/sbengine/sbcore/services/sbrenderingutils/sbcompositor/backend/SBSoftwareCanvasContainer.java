package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend;

/**
 * Software-based rendering backend for SBEngine canvas.
 * This implementation manages a raw pixel buffer and manually renders frames.
 */
public class SBSoftwareCanvasContainer extends SBCanvasContainer {

    private int[] pixelBuffer;

    public SBSoftwareCanvasContainer(int width, int height) {
        super(width, height);
        allocateBuffer(width, height);
    }

    private void allocateBuffer(int width, int height) {
        this.pixelBuffer = new int[width * height];
    }

    @Override
    protected void onResize(int width, int height) {
        allocateBuffer(width, height);
    }

    /**
     * Main rendering method.
     * This simple example just fills the screen with a color.
     */
    @Override
    public void render() {
        int color = 0xFF222222; // ARGB: fully opaque dark gray
        for (int i = 0; i < pixelBuffer.length; i++) {
            pixelBuffer[i] = color;
        }

        // TODO: Later: pass this to SBRawImage / SBGraphics2D renderer
    }

    /**
     * Returns the current raw pixel buffer.
     */
    public int[] getPixelBuffer() {
        return pixelBuffer;
    }

    /**
     * Gets the pixel at (x, y)
     */
    public int getPixel(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return 0;
        return pixelBuffer[y * width + x];
    }

    /**
     * Sets the pixel at (x, y)
     */
    public void setPixel(int x, int y, int argb) {
        if (x < 0 || y < 0 || x >= width || y >= height) return;
        pixelBuffer[y * width + x] = argb;
    }
}
