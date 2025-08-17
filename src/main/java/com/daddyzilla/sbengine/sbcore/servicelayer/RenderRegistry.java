package com.daddyzilla.sbengine.sbcore.servicelayer;

import java.util.Objects;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.bridgelayer.ServiceFactory;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.CompositorRig;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBCompositor;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBSceneGraph;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

public final class RenderRegistry {
    private RenderRegistry() {}

    public static final String DOMAIN = "render";
    public static final String FACTORY_RIG = "rig";

    /** Factory signature: create a graphics context bound to an SBRawImage. */
    @FunctionalInterface
    public interface GraphicsFactory { SBGraphics2D create(SBRawImage target); }

    /** Call once at startup, after AccessManager.initialize(...). */
    public static void register(AccessManager am, GraphicsFactory gf) {
        Objects.requireNonNull(am, "accessManager");
        Objects.requireNonNull(gf, "graphicsFactory");

        ServiceFactory<CompositorRig> rigFactory = (Object... args) -> {
            if (args.length < 1) throw new IllegalArgumentException("render.rig(surface)");
            SBCanvasSurface surface = (SBCanvasSurface) args[0];

            // Bridge servicelayer factory -> SB2DCanvas factory
            SB2DCanvas canvas = new SB2DCanvas(img -> gf.create(img));

            SBCompositor compositor = new SBCompositor().installDefaultPasses();
            SBSceneGraph scene = new SBSceneGraph();

            return new CompositorRig(surface, canvas, compositor, scene);
        };

        am.registerFactory(DOMAIN, FACTORY_RIG, rigFactory);
    }
}
