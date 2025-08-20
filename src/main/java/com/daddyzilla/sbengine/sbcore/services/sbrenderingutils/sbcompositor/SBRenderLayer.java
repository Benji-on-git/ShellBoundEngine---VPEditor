package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;

/**
 * A z-ordered drawable layer for the compositor.
 * 
 * Responsibilities:
 *  - Knows if it should render (visible flag).
 *  - Provides opacity (0..1).
 *  - Provides a z-order (lower z draws behind).
 *  - Knows how to render itself with an SBGraphics2D and a camera.
 */
public interface SBRenderLayer {

    /** If false, compositor skips rendering this layer. */
    boolean visible();

    /** 0..1 opacity; compositor should blend accordingly. */
    float opacity();

    /** Z sort key. Lower z draws first (behind higher values). */
    int z();

    /**
     * Draw the layer’s contents.
     *
     * @param g      graphics context for drawing
     * @param camera active camera (engine-agnostic)
     */
    void render(SBGraphics2D g, CoreCameraContract camera);
}
