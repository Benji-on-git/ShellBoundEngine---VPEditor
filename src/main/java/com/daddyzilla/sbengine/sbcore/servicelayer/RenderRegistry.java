package com.daddyzilla.sbengine.sbcore.servicelayer;

import java.util.Objects;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.CompositorRig;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBCompositor;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;

public final class RenderRegistry {
    private RenderRegistry() {}

    public static final String DOMAIN = "render";
    public static final String FACTORY_RIG = "rig";

    /** Call once at startup, after AccessManager.initialize(...). */
    public static void register(AccessManager am) {
        Objects.requireNonNull(am, "accessManager");

        ServiceFactory<CompositorRig> rigFactory = (Object... args) -> {
            if (args.length < 1) throw new IllegalArgumentException("render.rig(surface)");
            SBCanvasSurface surface = (SBCanvasSurface) args[0];

            SB2DCanvas canvas   = new SB2DCanvas();             // no GraphicsFactory needed
            SBCompositor comp   = new SBCompositor().installDefaultPasses();
            CoreSceneGraph2D scene  = new CoreSceneGraph2D();

            return new CompositorRig(surface, canvas, comp, scene);
        };

        am.registerFactory(DOMAIN, FACTORY_RIG, rigFactory);
    }
}
