package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import java.util.Objects;

public final class CanvasRenderSettings {

    public enum InterpolationMode {
        NEAREST,
        BILINEAR,
        BICUBIC,
        LANCZOS // placeholder for future kernels
    }

    public final InterpolationMode interpolation;
    public final boolean pixelSnapping;
    public final boolean halfPixelAlignment;

    public CanvasRenderSettings(InterpolationMode interpolation,
                                Object /*unused; kept for compat */ textAntialiasHint,
                                boolean pixelSnapping,
                                boolean halfPixelAlignment) {
        this.interpolation = Objects.requireNonNull(interpolation);
        this.pixelSnapping = pixelSnapping;
        this.halfPixelAlignment = halfPixelAlignment;
    }
}
