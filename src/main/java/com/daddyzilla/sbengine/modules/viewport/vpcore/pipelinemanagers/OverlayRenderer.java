package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;

/**
 * Overlay renderer that prefers SBAccess aliases and falls back to duck-typed reflection.
 * No direct dependency on SBGraphics2D, Renderable, or EditorToolManager.
 *
 * Expected aliases (optional but recommended):
 *   - "overlay.render" -> (obj, graphics, camera)  // per-overlay render
 *   - "tools.overlay"  -> (toolManager, graphics)  // tool overlay pass
 */
public class OverlayRenderer {

    /**
     * @param graphics     drawing context (e.g., SBGraphics2D), passed as Object to avoid imports
     * @param overlays     array of overlay objects; each should support "render(graphics[, camera])"
     * @param camera       camera implementing SBAccess.SBCamera2D
     * @param toolManager  optional tool manager; should support "renderOverlay(graphics)"
     */
    public void render(Object graphics, Object[] overlays, SBAccess.CoreCameraContract camera, Object toolManager) {
        // Overlays
        if (overlays != null) {
            for (Object ov : overlays) {
                if (ov == null) continue;

                // First try the alias bus: overlay.render(ov, graphics, camera)
                if (tryAlias("overlay.render", ov, graphics, camera)) continue;

                // Fallback: reflection on common shapes
                tryOverlayReflect(ov, graphics, camera);
            }
        }

        // Tool overlay (HUD etc.)
        if (toolManager != null) {
            // Preferred alias: tools.overlay(toolManager, graphics)
            if (!tryAlias("tools.overlay", toolManager, graphics)) {
                // Fallback: renderOverlay(graphics) / drawOverlay(graphics) / renderHUD(graphics)
                tryToolOverlayReflect(toolManager, graphics);
            }
        }
    }

    // ---------- alias helpers ----------

    private boolean tryAlias(String name, Object... args) {
        try {
            SBAccess.use(name, args);
            return true;
        } catch (RuntimeException ignored) {
            return false; // alias not registered; caller will reflect
        }
    }

    // ---------- reflection fallbacks ----------

    private void tryOverlayReflect(Object ov, Object graphics, SBAccess.CoreCameraContract camera) {
        Class<?> gCls = graphics.getClass();

        // 1) render(graphics, camera)
        if (invokeIfMatch(ov, "render", new Class<?>[]{ gCls, camera.getClass() }, graphics, camera)) return;

        // 2) render(graphics, <iface supertype of camera>) — try SBAccess.Ext.Camera2D
        try {
            Class<?> camIface = Class.forName(
                "com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess$Ext$Camera2D");
            if (invokeIfMatch(ov, "render", new Class<?>[]{ gCls, camIface }, graphics, camera)) return;
        } catch (ClassNotFoundException ignored) { /* ok */ }

        // 3) render(graphics)
        invokeIfMatch(ov, "render", new Class<?>[]{ gCls }, graphics);
    }

    private void tryToolOverlayReflect(Object tm, Object graphics) {
        Class<?> gCls = graphics.getClass();
        // common method names for tool HUD
        if (invokeIfMatch(tm, "renderOverlay", new Class<?>[]{ gCls }, graphics)) return;
        if (invokeIfMatch(tm, "drawOverlay",   new Class<?>[]{ gCls }, graphics)) return;
        invokeIfMatch(tm, "renderHUD",         new Class<?>[]{ gCls }, graphics);
    }

    private boolean invokeIfMatch(Object target, String name, Class<?>[] sig, Object... args) {
        try {
            var m = target.getClass().getMethod(name, sig);
            // sanity: ensure runtime objects are assignable to the declared signature
            var pts = m.getParameterTypes();
            for (int i = 0; i < pts.length; i++) {
                if (!pts[i].isInstance(args[i])) return false;
            }
            m.invoke(target, args);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
