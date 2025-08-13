package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBDrawCommand;

/** Line in screen space. Backend chooses AA technique. */
public final class DrawLineCommand implements SBDrawCommand {
    public final float x1, y1, x2, y2, thickness;
    public final float[] rgbaOverride; // nullable
    public DrawLineCommand(float x1, float y1, float x2, float y2, float thickness, float[] rgbaOverride) {
        this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2; this.thickness = thickness; this.rgbaOverride = rgbaOverride;
    }
}
