package com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state;

public enum BlendMode {
    OPAQUE,
    ALPHA,          // premultiplied source alpha
    ALPHA_OVER,     // straight alpha over
    ALPHA_UNDER,    // straight alpha under
    PREMULTIPLIED,  // premultiplied "over"
    ADDITIVE,
    MULTIPLY
}
