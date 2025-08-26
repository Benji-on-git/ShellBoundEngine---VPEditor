package com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state;

/** Optional scissor rectangle in pixels. */
public final class ScissorRect {
    public final boolean enabled;
    public final int x, y, w, h;
    public ScissorRect(boolean enabled, int x, int y, int w, int h) {
        this.enabled = enabled; this.x = x; this.y = y; this.w = w; this.h = h;
    }
    public static ScissorRect disabled() { return new ScissorRect(false, 0, 0, 0, 0); }
}
