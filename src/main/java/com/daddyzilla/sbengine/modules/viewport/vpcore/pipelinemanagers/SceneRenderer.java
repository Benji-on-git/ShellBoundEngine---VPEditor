package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;

/**
 * Scene renderer that routes entirely through SBAccess.
 * Prefers the alias bus ("render" -> "scene.render"), with a reflection fallback.
 */
public class SceneRenderer {

    /**
     * Render a scene using the shorthand bus.
     * @param graphics  2D draw context (e.g., SBGraphics2D) — passed as Object to avoid imports
     * @param scene     scene graph object
     * @param camera    camera implementing SBAccess.SBCamera2D
     */
    public void render(Object graphics, Object scene, SBAccess.CoreCameraContract camera) {
        if (graphics == null || scene == null || camera == null) return;

        // Preferred: alias bus
        try {
            SBAccess.use("render", scene, graphics, camera);
            return;
        } catch (RuntimeException ignored) {
            // fall back to reflection
        }

        // Duck-typed reflection fallback
        try {
            var methods = scene.getClass().getMethods();
            for (var m : methods) {
                if (!m.getName().equals("render")) continue;
                var p = m.getParameterTypes();
                if (p.length == 2 && p[0].isInstance(graphics) && p[1].isInstance(camera)) {
                    m.invoke(scene, graphics, camera);
                    return;
                }
            }
            for (var m : methods) {
                if (!m.getName().equals("render")) continue;
                var p = m.getParameterTypes();
                if (p.length == 1 && p[0].isInstance(graphics)) {
                    m.invoke(scene, graphics);
                    return;
                }
            }
        } catch (Throwable ignored) {
            // best-effort
        }
    }
}
