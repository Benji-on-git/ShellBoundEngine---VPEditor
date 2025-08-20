package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * Stateless pipeline that performs the actual drawing.
 * AWT-free. Uses SBAccess shorthand for scene/camera/G2D.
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
     * @param scene       SceneGraph-like object (duck typed). Must support a "render(SBGraphics2D, camera)" method,
     *                    or be wired via SBAccess alias "scene.render".
     * @param overlays    Optional overlay list (may be null).
     * @param tools       Optional tool manager (reserved for future use; may be null).
     * @param bgARGB      Background color (0xAARRGGBB).
     * @param settings    Rendering settings (interpolation modes etc).
     * @param clip        Optional dirty rect in framebuffer space (nullable).
     */
    public void renderTo(SBRawImage framebuffer,
                         CoreCameraContract camera,
                         Object scene,
                         CoreRenderable2D[] overlays,
                         EditorToolManager tools,
                         int bgARGB,
                         CanvasRenderSettings settings,
                         IntRect clip) {

        if (framebuffer == null || camera == null || scene == null) return;

        final int fbW = framebuffer.getWidth();
        final int fbH = framebuffer.getHeight();

        // Keep camera viewport in sync (via SBAccess shorthand "Cam")
        SBAccess.use("Cam", camera, fbW, fbH);

        // Create G2D from the raw image (through helpers so we can keep the callsites clean)
        SBGraphics2D g = SBAccess.fix().g2d(framebuffer);

        // Clear background (full or clipped) using the g2d shorthand methods
        if (clip != null) {
            IntRect c = clip.intersect(fbW, fbH);
            if (c.isEmpty()) return;
            SBAccess.use("color", g, bgARGB);
            SBAccess.use("fill", g, c.x, c.y, c.w, c.h);
        } else {
            SBAccess.use("color", g, bgARGB);
            SBAccess.use("fill", g, 0, 0, fbW, fbH);
        }

        // Draw scene (prefer alias; fall back to duck-typed reflection)
        if (!trySceneRenderAlias(scene, g, camera)) {
            trySceneRenderReflect(scene, g, camera);
        }

        // Draw overlays
        if (overlays != null) {
            for (CoreRenderable2D r : overlays) {
                if (r != null) r.render(g, camera);
            }
        }

        // (tools/settings currently unused here; kept for forward-compat)
    }

    /** Backward-compatible overload: full redraw (no clip). */
    public void renderTo(SBRawImage framebuffer,
                         CoreCameraContract camera,
                         Object scene,
                         CoreRenderable2D[] overlays,
                         EditorToolManager tools,
                         int bgARGB,
                         CanvasRenderSettings settings) {
        renderTo(framebuffer, camera, scene, overlays, tools, bgARGB, settings, null);
    }

    // --- helpers ----------------------------------------------------------------

    /** Try SBAccess alias first: "scene.render" expects (scene, g2d, camera). */
    private boolean trySceneRenderAlias(Object scene, SBGraphics2D g, CoreCameraContract cam) {
        try {
            SBAccess.use("render", scene, g, cam);
            return true;
        } catch (RuntimeException ex) {
            // If the alias isn't registered, AccessManager will throw; we fall back to reflection.
            return false;
        }
    }

    /** Duck-typed reflection: find a render(...) that matches (SBGraphics2D, <any camera-ish>). */
    private void trySceneRenderReflect(Object scene, SBGraphics2D g, CoreCameraContract cam) {
        try {
            // 1) Try exact signature: render(SBGraphics2D, Camera)
            try {
                var m = scene.getClass().getMethod("render",
                        SBGraphics2D.class,
                        cam.getClass());
                m.invoke(scene, g, cam);
                return;
            } catch (NoSuchMethodException ignored) { /* keep trying */ }

            // 2) Try interface signature: render(SBGraphics2D, SBAccess.Ext.Camera2D)
            try {
                Class<?> camIf = Class.forName(
                        "com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess$Ext$Camera2D");
                var m = scene.getClass().getMethod("render",
                        SBGraphics2D.class, camIf);
                m.invoke(scene, g, cam);
                return;
            } catch (NoSuchMethodException | ClassNotFoundException ignored) { /* keep trying */ }

            // 3) Try single-arg render(SBGraphics2D) if camera-less path exists
            try {
                var m = scene.getClass().getMethod("render", SBGraphics2D.class);
                m.invoke(scene, g);
            } catch (NoSuchMethodException ignored) {
                // No viable signature; nothing to do.
            }
        } catch (Throwable t) {
            // Best-effort; swallow to keep pipeline resilient
        }
    }
}
