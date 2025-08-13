package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.color.SBColor;

/** Solid fill rectangle. Optional per-primitive SBColor override. */
public final class FillRectCommand implements SBDrawCommand {
    public final float x, y, w, h;
    public final SBColor color; // nullable override

    public FillRectCommand(float x, float y, float w, float h, SBColor color) {
        this.x = x; this.y = y; this.w = w; this.h = h; this.color = color;
    }
}
