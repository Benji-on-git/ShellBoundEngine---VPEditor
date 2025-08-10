package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate;

/** Blend modes mirrored by both software and GPU backends. */
public enum NewSBBlendMode {
    OPAQUE,        // overwrite
    ALPHA,         // src over dest
    ALPHA_UNDER,   // src under dest (software supports; GPU may emulate)
    ADDITIVE,
    MULTIPLY,
    PREMULTIPLIED
}
