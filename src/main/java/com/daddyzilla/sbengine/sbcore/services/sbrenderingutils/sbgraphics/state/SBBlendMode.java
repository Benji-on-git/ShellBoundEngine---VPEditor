package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state;

/** Blend modes mirrored by both software and GPU backends. */
public enum SBBlendMode {
    OPAQUE,        // overwrite
    ALPHA,         // src over dest
    ALPHA_UNDER,   // src under dest (software supports; GPU may emulate)
    ADDITIVE,
    MULTIPLY,
    PREMULTIPLIED
}
