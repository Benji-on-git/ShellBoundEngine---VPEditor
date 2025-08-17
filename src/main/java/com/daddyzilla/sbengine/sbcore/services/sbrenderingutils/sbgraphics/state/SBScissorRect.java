package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state;

/** Optional scissor rectangle in pixels. */
public final class SBScissorRect {
    public final boolean enabled;
    public final int x, y, w, h;
    public SBScissorRect(boolean enabled, int x, int y, int w, int h) {
        this.enabled = enabled; this.x = x; this.y = y; this.w = w; this.h = h;
    }
    public static SBScissorRect disabled() { return new SBScissorRect(false, 0, 0, 0, 0); }
}
