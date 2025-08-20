package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;

/**
 * Decides whether to do a full redraw or a partial (dirty-rect) redraw this frame.
 * AWT-free: uses IntRect instead of java.awt.Rectangle.
 *
 * Usage per frame:
 *   FramePlan plan = redrawer.planFrame(camera);
 *   pipeline.renderTo(..., plan.full ? null : plan.clip);
 *   redrawer.frameRendered();
 *
 * Tools/layers can call addDirtyRegion(x, y, w, h) anytime.
 */
public final class ViewportRedrawer {

    private static final int PAD = 1; // inflate dirty rect to cover AA/stroke bleed

    // feature switch
    private boolean enabled = true;

    // last camera snapshot
    private float lastX = Float.NaN, lastY = Float.NaN, lastZoom = Float.NaN;
    private int lastVW = -1, lastVH = -1;

    // per-frame accumulated region + full redraw flag
    private IntRect dirty = null;
    private boolean forceFull = true; // first frame should redraw fully

    /** Minimal int rectangle. */
    public static final class IntRect {
        public final int x, y, w, h;
        public IntRect(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
        public boolean isEmpty() { return w <= 0 || h <= 0; }
        public int x2() { return x + w; }
        public int y2() { return y + h; }
        public static IntRect union(IntRect a, IntRect b) {
            if (a == null) return b;
            if (b == null) return a;
            int nx = Math.min(a.x, b.x);
            int ny = Math.min(a.y, b.y);
            int nx2 = Math.max(a.x2(), b.x2());
            int ny2 = Math.max(a.y2(), b.y2());
            return new IntRect(nx, ny, nx2 - nx, ny2 - ny);
        }
    }

    /** Enable/disable dirty-rect optimization globally. */
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }

    /** Add a screen-space dirty region to redraw this frame. */
    public void addDirtyRegion(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return;
        IntRect r = new IntRect(x - PAD, y - PAD, w + 2 * PAD, h + 2 * PAD);
        dirty = IntRect.union(dirty, r);
    }

    /** Force a full redraw next frame (e.g., quality toggle, resize, mode change). */
    public void forceFullRedraw() { forceFull = true; }

    /** Compute the redraw plan for this frame based on camera delta + queued dirty regions. */
    public FramePlan planFrame(CoreCameraContract cam) {
        boolean camChanged = false;
        if (cam != null) {
            float cx = cam.getX(), cy = cam.getY(), cz = cam.getZoom();
            int vw = (int) cam.getViewportWidth(), vh = (int) cam.getViewportHeight();
            camChanged = Float.compare(cx, lastX) != 0
                      || Float.compare(cy, lastY) != 0
                      || Float.compare(cz, lastZoom) != 0
                      || vw != lastVW || vh != lastVH;
            lastX = cx; lastY = cy; lastZoom = cz; lastVW = vw; lastVH = vh;
        }

        if (!enabled || forceFull || camChanged || dirty == null) {
            return FramePlan.full();
        }
        return FramePlan.partial(dirty);
    }

    /** Must be called after the pipeline finishes rendering the current frame. */
    public void frameRendered() {
        dirty = null;
        forceFull = false;
    }

    /* ---------------- plan ---------------- */

    public static final class FramePlan {
        public final boolean full;
        public final IntRect clip; // non-null only if !full

        private FramePlan(boolean full, IntRect clip) {
            this.full = full;
            this.clip = clip;
        }

        public static FramePlan full() { return new FramePlan(true, null); }
        public static FramePlan partial(IntRect clip) { return new FramePlan(false, clip); }
    }
}
