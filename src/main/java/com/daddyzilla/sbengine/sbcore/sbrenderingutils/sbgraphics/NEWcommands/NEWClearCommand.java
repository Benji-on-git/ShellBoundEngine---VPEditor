package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWcommands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NewSBDrawCommand;

/** Clear the frame to an RGBA color (0..1). */
public final class NEWClearCommand implements NewSBDrawCommand {
    public final float r, g, b, a;
    public NEWClearCommand(float r, float g, float b, float a) {
        this.r = r; this.g = g; this.b = b; this.a = a;
    }
}
