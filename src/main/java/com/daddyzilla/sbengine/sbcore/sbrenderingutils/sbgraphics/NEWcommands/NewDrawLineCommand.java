package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWcommands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NewSBDrawCommand;

/** Line in screen space. Backend chooses AA technique. */
public final class NewDrawLineCommand implements NewSBDrawCommand {
    public final float x1, y1, x2, y2, thickness;
    public final float[] rgbaOverride; // nullable
    public NewDrawLineCommand(float x1, float y1, float x2, float y2, float thickness, float[] rgbaOverride) {
        this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2; this.thickness = thickness; this.rgbaOverride = rgbaOverride;
    }
}
