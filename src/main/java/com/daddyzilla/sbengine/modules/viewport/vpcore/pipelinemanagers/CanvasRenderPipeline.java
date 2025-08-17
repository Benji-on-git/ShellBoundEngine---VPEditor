package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBSceneGraph;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * Stateless pipeline that performs the actual drawing.
 * AWT-free. Supports optional clip (dirty rect) via an int-rect.
 */
public class CanvasRenderPipeline {

    /** Simple int rectangle for clipping. */
    public static final class IntRect {
        public final int x, y, w, h;
        public IntRect(int x, int y, int w, int h) { this.x=x; this.y=y; this.w=w; this.h=h; }
        public boolean isEmpty() { return w <= 0 || h <= 0; }
        public IntRect intersect(int maxW, int maxH) {
            int nx = Math.max(0, x);
            int ny = Math.max(0, y);
            int nx2 = Math.min(maxW, x + w);
            int ny2 = Math.min(maxH, y + h);
            int nw = nx2 - nx;
            int nh = ny2 - ny;
            return nw <= 0 || nh <= 0 ? new IntRect(0,0,0,0) : new IntRect(nx, ny, nw, nh);
        }
    }

    /**
     * Preferred entry point: renders to the framebuffer, optionally constrained to a clip rect.
     * If {@code clip} is null, the whole framebuffer is cleared and redrawn.
     *
     * @param framebuffer Target ARGB image to draw into.
     * @param camera      Camera supplying world→screen transform and viewport size.
     * @param scene       SceneGraph that will draw layers.
     * @param overlays    Optional overlay list (may be null).
     * @param tools       Optional tool manager (reserved for future use; may be null).
     * @param bgARGB      Background color (0xAARRGGBB).
     * @param settings    Rendering settings (interpolation modes etc).
     * @param clip        Optional dirty rect in framebuffer space (nullable).
     */
    public void renderTo(SBRawImage framebuffer,
                         Camera camera,
                         SBSceneGraph scene,
                         Renderable[] overlays,
                         EditorToolManager tools,
                         int bgARGB,
                         CanvasRenderSettings settings,
                         IntRect clip) {

        if (framebuffer == null || camera == null || scene == null) return;

        final int fbW = framebuffer.getWidth();
        final int fbH = framebuffer.getHeight();

        // Ensure camera viewport is up-to-date
        camera.setViewportSize(fbW, fbH);

        SBGraphics2D g = framebuffer.createGraphics();

        // Clear background (full or clipped)
        if (clip != null) {
            IntRect c = clip.intersect(fbW, fbH);
            if (c.isEmpty()) return;
            g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE)
             .setColor(bgARGB)
             .fillRect(c.x, c.y, c.w, c.h);
        } else {
            g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE)
             .setColor(bgARGB)
             .fillRect(0, 0, fbW, fbH);
        }

        // Pixel snapping / half-pixel alignment flags are available in 'settings' if you
        // want to branch drawing behavior. For now, primitives are integer-based already.

        // Draw scene
        scene.render(g, camera);

        // Draw overlays (screen-space or world-space according to each overlay implementation)
        if (overlays != null) {
            for (Renderable r : overlays) {
                if (r != null) r.render(g, camera);
            }
        }

        // HUD: omitted (no text API yet). We can add later when SBText rendering lands.
    }

    /** Backward-compatible overload: full redraw (no clip). */
    public void renderTo(SBRawImage framebuffer,
                         Camera camera,
                         SBSceneGraph scene,
                         Renderable[] overlays,
                         EditorToolManager tools,
                         int bgARGB,
                         CanvasRenderSettings settings) {
        renderTo(framebuffer, camera, scene, overlays, tools, bgARGB, settings, null);
    }
}
