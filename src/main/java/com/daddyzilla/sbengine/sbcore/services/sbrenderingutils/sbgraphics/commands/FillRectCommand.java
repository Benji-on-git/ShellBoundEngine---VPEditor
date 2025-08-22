package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/** Solid fill rectangle. Optional per-primitive SBColor override. */
public final class FillRectCommand implements SBDrawCommand {
    public final float x, y, w, h;
    public final ColorObject color; // nullable override

    public FillRectCommand(float x, float y, float w, float h, ColorObject color) {
        this.x = x; this.y = y; this.w = w; this.h = h; this.color = color;
    }
}
