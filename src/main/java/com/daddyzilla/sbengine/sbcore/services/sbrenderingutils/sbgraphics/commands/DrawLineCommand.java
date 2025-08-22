package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/** Line in screen space. Backend chooses AA technique. */
public final class DrawLineCommand implements SBDrawCommand {
    public final float x1, y1, x2, y2;
    public final float thickness;
    public final ColorObject color; // nullable

    public DrawLineCommand(float x1, float y1, float x2, float y2, float thickness, ColorObject color) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.thickness = thickness;
        this.color = color;
    }

    /** Convenience constructor with default thickness of 1.0f */
    public DrawLineCommand(float x1, float y1, float x2, float y2, ColorObject color) {
        this(x1, y1, x2, y2, 1.0f, color);
    }
}
