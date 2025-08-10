package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWcommands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NewSBDrawCommand;

/** Solid fill rectangle in current state. Optional per-primitive RGBA override (0..1) */
public final class NEWFillRectCommand implements NewSBDrawCommand {
    public final float x, y, w, h;
    public final float[] rgbaOverride; // nullable
    public NEWFillRectCommand(float x, float y, float w, float h, float[] rgbaOverride) {
        this.x = x; this.y = y; this.w = w; this.h = h; this.rgbaOverride = rgbaOverride;
    }
}
