package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor;

/** Minimal 2D camera contract for the compositor. */
public interface SBCamera2D {
    /** World center X. */
    float getX();

    /** World center Y. */
    float getY();

    /** Zoom scale (1.0 = 1:1). */
    float getZoom();
}
