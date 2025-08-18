package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;

/**
 * AWT-free background renderer.
 * Uses SBAccess shorthand aliases (ToolColor/ToolFill).
 */
public class BackgroundRenderer {

    /**
     * Clears the viewport to a solid color.
     *
     * @param g   SBGraphics2D context (as Object to avoid direct import)
     * @param w   width in pixels
     * @param h   height in pixels
     * @param bgR red   (0–255)
     * @param bgG green (0–255)
     * @param bgB blue  (0–255)
     * @param bgA alpha (0–255)
     */
    public void clear(Object g, int w, int h, int bgR, int bgG, int bgB, int bgA) {
        // pack RGBA -> ARGB
        int argb = ((bgA & 0xFF) << 24)
                 | ((bgR & 0xFF) << 16)
                 | ((bgG & 0xFF) << 8)
                 |  (bgB & 0xFF);

        // shorthand aliases registered in RenderingInitializer
        SBAccess.call("ToolColor", g, argb);
        SBAccess.call("ToolFill",  g, 0, 0, w, h);
    }
}
