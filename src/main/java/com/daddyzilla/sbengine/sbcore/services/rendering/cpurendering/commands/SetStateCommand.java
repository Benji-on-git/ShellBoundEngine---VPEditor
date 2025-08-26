package com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.commands;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.CoreDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state.BlendMode;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state.ScissorRect;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state.Tint;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state.Transform2D;

/** Sets current state. Any field may be null = keep previous. */
public final class SetStateCommand implements CoreDrawCommand {
    public final BlendMode blendMode;  // nullable
    public final ScissorRect scissor;  // nullable (use enabled=false to explicitly disable)
    public final Transform2D transform; // nullable
    public final Tint tint;            // nullable

    public SetStateCommand(BlendMode blendMode,
                              ScissorRect scissor,
                              Transform2D transform,
                              Tint tint) {
        this.blendMode = blendMode;
        this.scissor = scissor;
        this.transform = transform;
        this.tint = tint;
    }
}
