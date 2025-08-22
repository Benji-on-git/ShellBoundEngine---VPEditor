package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import com.daddyzilla.sbengine.modules.viewport.vpcore.*;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** OpenGL back-end – software fallback until GL path is implemented. */
public class LWJGLRenderer implements RenderPass {

    @Override
    public void init(VPConfig cfg) {
        System.out.println("[LWJGLRenderer] Init – TODO");
    }

    @Override
    public void render(VPState st) {
        if (st == null) return;

        // Backbuffer from state
        final SBRawImage dst = st.getBackbuffer();
        if (dst == null) return;

        // Wrap in G2D
        final SBGraphics2D g = new SBGraphics2D(dst);

        // Clear (dark gray)
        g.setColor(0xFF1E1E1E);
        g.fillRect(0, 0, dst.getWidth(), dst.getHeight());

        // Scene + camera
        final CoreSceneGraph2D scene = st.getScene();
        final CoreCameraContract cam = st.getCamera();
        if (scene == null || cam == null) return;

        // Render all layers (visibility-aware)
        for (CoreLayerContract layer : scene.getLayers()) {
            FrameworkUtils.renderLayer(layer, g, cam);
        }
    }

    @Override
    public void render(VPState st, CoreRenderable2D... overlays) {
        // Base pass
        render(st);

        if (st == null || overlays == null || overlays.length == 0) return;

        final SBRawImage dst = st.getBackbuffer();
        final CoreCameraContract cam = st.getCamera();
        if (dst == null || cam == null) return;

        final SBGraphics2D g = new SBGraphics2D(dst);

        // Draw overlays last
        for (CoreRenderable2D o : overlays) {
            if (o == null) continue;

            try {
                // Layers: use the standard layer render (respects visibility, etc.)
                if (o instanceof CoreLayerContract layer) {
                    FrameworkUtils.renderLayer(layer, g, cam);
                    continue;
                }

                // Other renderables: try common signatures via reflection
                if (tryInvoke(o, "renderRaw",
                        new Class<?>[]{SBGraphics2D.class, CoreCameraContract.class}, g, cam)) continue;

                if (tryInvoke(o, "render",
                        new Class<?>[]{SBGraphics2D.class, CoreCameraContract.class}, g, cam)) continue;

                if (tryInvoke(o, "render",
                        new Class<?>[]{SBGraphics2D.class}, g)) continue;

                // Last resort: ignore
            } catch (Throwable ignored) {
                // keep overlays resilient
            }
        }
    }

    @Override
    public void shutdown() {
        System.out.println("[LWJGLRenderer] Shutdown");
    }

    // ---- helpers ----
    private static boolean tryInvoke(Object target, String name, Class<?>[] sig, Object... args) {
        try {
            var m = target.getClass().getMethod(name, sig);
            m.setAccessible(true);
            m.invoke(target, args);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
