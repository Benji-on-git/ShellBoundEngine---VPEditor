package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend;

import java.util.function.Consumer;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

/** Engine-owned viewport surface abstraction (no AWT/Swing types). */
public interface SBCanvasSurface {
    // Present a new device-pixel frame 1:1
    void present(SBRawImage frame);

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
