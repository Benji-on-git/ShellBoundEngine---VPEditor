package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.function.Function;

/**
 * AWT-free 2D canvas that VPManager expects.
 */
public class SB2DCanvas {

    private static final int MAX_DIM = 16384;

    private SBRawImage framebuffer;
    private int clearARGB = 0xFF3C3C3C;
    private boolean dirtyRects = false;

    private SBCamera2D  camera;     // VP Camera implements this via SBAccess.Ext.Camera2D
    private SBSceneGraph scene;     // core scene graph
    private Object       toolManager;

    private boolean dirty = true;

    // Optional graphics factory (lets servicelayer override how SBGraphics2D is created)
    private final Function<SBRawImage, SBGraphics2D> graphicsFactory;

    /** Default: use SBRawImage.createGraphics(). */
    public SB2DCanvas() {
        this.graphicsFactory = null;
    }

    /** Factory-aware: use provided creator for SBGraphics2D instances. */
    public SB2DCanvas(Function<SBRawImage, SBGraphics2D> graphicsFactory) {
        this.graphicsFactory = graphicsFactory;
    }

    // ---- Wiring API expected by VPManager ----
    public void setBackgroundARGB(int argb) { this.clearARGB = argb; markDirty(); }

    public void setCamera(SBCamera2D cam) { this.camera = cam; markDirty(); }
    // Tolerant overload (accepts VP camera without import leakage)
    public void setCamera(Object cam) {
        if (cam instanceof SBCamera2D c) { this.camera = c; markDirty(); }
    }

    public void setSceneGraph(SBSceneGraph g) { this.scene = g; markDirty(); }

    public void setToolManager(Object tm) { this.toolManager = tm; /* reserved */ }

    public void setDirtyRectanglesEnabled(boolean enabled) { this.dirtyRects = enabled; markDirty(); }
    public boolean isDirtyRectanglesEnabled() { return dirtyRects; }

    // VP calls this signature; keep generic to avoid VP type imports
    public void init(Object cfg) { /* no-op; VP immediately calls resize() */ }

    public void resize(int w, int h) {
        int cw = clamp(w), ch = clamp(h);
        if (cw <= 0 || ch <= 0) { framebuffer = null; return; }
        if (framebuffer != null && framebuffer.getWidth() == cw && framebuffer.getHeight() == ch) return;
        framebuffer = new SBRawImage(cw, ch, clearARGB);
        markDirty();
    }

    public void markDirty() { dirty = true; }
    public boolean isDirty() { return dirty; }
    public void markDirtyRegion(int x, int y, int w, int h) { dirty = true; }

    public SBGraphics2D createGraphics() {
        ensureFramebuffer();
        if (graphicsFactory != null) return graphicsFactory.apply(framebuffer);
        return framebuffer.createGraphics();
    }

    /** Render the scene + optional overlay(s). */
    public void render(Object state, Object... overlays) {
        if (framebuffer == null || scene == null) return;
        if (!dirty && !dirtyRects) return;

        SBGraphics2D g = createGraphics();
        g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE);
        g.setColor(clearARGB);
        g.fillRect(0, 0, framebuffer.getWidth(), framebuffer.getHeight());

        // world + UI
        scene.render(g, camera);

        // Simple overlay hook: try draw(SBRawImage) or render(SBGraphics2D)
        if (overlays != null) {
            for (Object ov : overlays) {
                if (ov == null) continue;
                try { ov.getClass().getMethod("drawOverlays", SBRawImage.class).invoke(ov, framebuffer); continue; }
                catch (Throwable ignored) {}
                try { ov.getClass().getMethod("draw", SBRawImage.class).invoke(ov, framebuffer); continue; }
                catch (Throwable ignored) {}
                try { ov.getClass().getMethod("render", SBGraphics2D.class).invoke(ov, g); }
                catch (Throwable ignored) {}
            }
        }

        dirty = false;
    }

    public SBRawImage getFrame() { return framebuffer; }

    // ---- helpers ----
    private void ensureFramebuffer() {
        if (framebuffer == null) framebuffer = new SBRawImage(1, 1, clearARGB);
    }

    private int clamp(int d) {
        if (d <= 0) return 0;
        return Math.min(d, MAX_DIM);
    }
}
