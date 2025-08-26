package com.daddyzilla.sbengine.sbcore.services.rendering.core;

/** Minimal interface the engine uses to put pixels on screen. */
public interface PixelPresenter {
    /** Create/show the window at a logical size. */
    void open(int logicalWidth, int logicalHeight, String title);

    /** Close the window and free resources. */
    void close();

    /** Called when the UI size changes (logical pixels). */
    void resizeLogical(int logicalWidth, int logicalHeight);

    /** Present the device-pixel framebuffer 1:1 to the screen. */
    void present(RawImage frame);

    /** Current device scale factors (1, 2, …). */
    int getDeviceScaleX();
    int getDeviceScaleY();

    /** Current window client size in logical pixels. */
    int getLogicalWidth();
    int getLogicalHeight();
}
