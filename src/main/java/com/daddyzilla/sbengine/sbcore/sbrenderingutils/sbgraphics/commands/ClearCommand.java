package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBDrawCommand;

/** Clear the frame to an RGBA color (0..1). */
public final class ClearCommand implements SBDrawCommand {
    public final float r, g, b, a;
    public ClearCommand(float r, float g, float b, float a) {
        this.r = r; this.g = g; this.b = b; this.a = a;
    }
}
