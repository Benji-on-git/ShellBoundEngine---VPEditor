package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor;

import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

/** Thin bundle that wires surface + canvas + compositor + scene. */
public final class CompositorRig {
    public final SBCanvasSurface surface;
    public final SB2DCanvas      canvas;
    public final SBCompositor    compositor;
    public final CoreSceneGraph2D    scene;

    public CompositorRig(SBCanvasSurface surface,
                         SB2DCanvas canvas,
                         SBCompositor compositor,
                         CoreSceneGraph2D scene) {
        this.surface    = surface;
        this.canvas     = canvas;
        this.compositor = compositor;
        this.scene      = scene;
    }

    /** Convenience: render with the compositor and present to the surface. */
    public void renderAndPresent(int logicalW, int logicalH,
                                 int deviceScaleX, int deviceScaleY,
                                 int clearARGB) {
        SBCompositorContext ctx = new SBCompositorContext(
                canvas, logicalW, logicalH, deviceScaleX, deviceScaleY, clearARGB
        );
        compositor.render(ctx);
        SBRawImage frame = canvas.getFrame();
        if (frame != null) surface.present(frame);
    }
}
