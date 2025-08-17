package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Immutable render context for SBCompositor. */
public final class SBCompositorContext {
    private final SB2DCanvas canvas;
    private final int logicalWidth;
    private final int logicalHeight;
    private final int deviceScaleX;
    private final int deviceScaleY;
    private final int clearARGB;

    public SBCompositorContext(SB2DCanvas canvas,
                               int logicalWidth, int logicalHeight,
                               int deviceScaleX, int deviceScaleY,
                               int clearARGB) {
        if (canvas == null) throw new IllegalArgumentException("canvas == null");
        this.canvas = canvas;
        this.logicalWidth  = Math.max(1, logicalWidth);
        this.logicalHeight = Math.max(1, logicalHeight);
        this.deviceScaleX  = Math.max(1, deviceScaleX);
        this.deviceScaleY  = Math.max(1, deviceScaleY);
        this.clearARGB     = clearARGB;
    }

    public static SBCompositorContext of(SB2DCanvas canvas,
                                         int logicalWidth, int logicalHeight,
                                         int deviceScaleX, int deviceScaleY,
                                         int clearARGB) {
        return new SBCompositorContext(canvas, logicalWidth, logicalHeight, deviceScaleX, deviceScaleY, clearARGB);
    }

    public SB2DCanvas getCanvas()         { return canvas; }
    public int getLogicalWidth()          { return logicalWidth; }
    public int getLogicalHeight()         { return logicalHeight; }
    public int getDeviceScaleX()          { return deviceScaleX; }
    public int getDeviceScaleY()          { return deviceScaleY; }
    public int getClearARGB()             { return clearARGB; }

    /** Convenience: forwarder so callers can draw into the canvas directly if needed. */
    public SBGraphics2D createGraphics()  { return canvas.createGraphics(); }
}
