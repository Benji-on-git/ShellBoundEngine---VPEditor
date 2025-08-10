package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWcommands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NewSBDrawCommand;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate.NEWSBTint;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate.NEWSBTransform2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate.NewSBBlendMode;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate.NEWSBScissorRect;

/** Sets current state. Any field may be null = keep previous. */
public final class NEWSetStateCommand implements NewSBDrawCommand {
    public final NewSBBlendMode blendMode;  // nullable
    public final NEWSBScissorRect scissor;  // nullable (use enabled=false to explicitly disable)
    public final NEWSBTransform2D transform; // nullable
    public final NEWSBTint tint;            // nullable

    public NEWSetStateCommand(NewSBBlendMode blendMode,
                              NEWSBScissorRect scissor,
                              NEWSBTransform2D transform,
                              NEWSBTint tint) {
        this.blendMode = blendMode;
        this.scissor = scissor;
        this.transform = transform;
        this.tint = tint;
    }
}
