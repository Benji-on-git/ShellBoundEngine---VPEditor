package com.daddyzilla.sbengine.sbcore.services.rendering.sbcompositor.backend;

import java.util.function.Consumer;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;

/** Engine-owned viewport surface abstraction (no AWT/Swing types). */
public interface SBCanvasSurface {
    // Present a new device-pixel frame 1:1
    void present(RawImage frame);

    // Logical (UI) size and device scale
    int getLogicalWidth();
    int getLogicalHeight();
    int getDeviceScaleX();
    int getDeviceScaleY();

    // Notify when logical size changes (e.g., window/panel resized)
    void onResize(Consumer<SBCanvasSurface> listener);

    // Optional: background color (ARGB)
    void setBackgroundARGB(int argb);

    // Lifecycle hooks (optional for embedded implementations)
    void open(int logicalWidth, int logicalHeight, String title);
    void close();
}
