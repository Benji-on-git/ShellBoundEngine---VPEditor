package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * AWT-free background renderer.
 * Uses SBEngine's native 2D graphics API.
 */
public class BackgroundRenderer {

    /**
     * Clears the viewport to a solid color.
     *
     * @param g   SBGraphics2D context
     * @param w   width in pixels
     * @param h   height in pixels
     * @param bgR red   (0–255)
     * @param bgG green (0–255)
     * @param bgB blue  (0–255)
     * @param bgA alpha (0–255)
     */
    public void clear(SBGraphics2D g, int w, int h, int bgR, int bgG, int bgB, int bgA) {
        g.setColor(bgR, bgG, bgB, bgA);
        g.fillRect(0, 0, w, h);
    }
}
