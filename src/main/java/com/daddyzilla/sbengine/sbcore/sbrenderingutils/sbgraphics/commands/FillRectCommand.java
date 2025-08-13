package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBDrawCommand;

/** Solid fill rectangle in current state. Optional per-primitive RGBA override (0..1) */
public final class FillRectCommand implements SBDrawCommand {
    public final float x, y, w, h;
    public final float[] rgbaOverride; // nullable
    public FillRectCommand(float x, float y, float w, float h, float[] rgbaOverride) {
        this.x = x; this.y = y; this.w = w; this.h = h; this.rgbaOverride = rgbaOverride;
    }
}
