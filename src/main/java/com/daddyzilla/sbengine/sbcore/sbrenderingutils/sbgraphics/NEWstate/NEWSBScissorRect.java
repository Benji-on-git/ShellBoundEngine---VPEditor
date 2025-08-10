package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate;

/** Optional scissor rectangle in pixels. */
public final class NEWSBScissorRect {
    public final boolean enabled;
    public final int x, y, w, h;
    public NEWSBScissorRect(boolean enabled, int x, int y, int w, int h) {
        this.enabled = enabled; this.x = x; this.y = y; this.w = w; this.h = h;
    }
    public static NEWSBScissorRect disabled() { return new NEWSBScissorRect(false, 0, 0, 0, 0); }
}
