package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state.SBBlendMode;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state.SBScissorRect;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state.SBTint;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state.SBTransform2D;

/** Sets current state. Any field may be null = keep previous. */
public final class SetStateCommand implements SBDrawCommand {
    public final SBBlendMode blendMode;  // nullable
    public final SBScissorRect scissor;  // nullable (use enabled=false to explicitly disable)
    public final SBTransform2D transform; // nullable
    public final SBTint tint;            // nullable

    public SetStateCommand(SBBlendMode blendMode,
                              SBScissorRect scissor,
                              SBTransform2D transform,
                              SBTint tint) {
        this.blendMode = blendMode;
        this.scissor = scissor;
        this.transform = transform;
        this.tint = tint;
    }
}
