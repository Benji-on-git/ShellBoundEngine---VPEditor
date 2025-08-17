package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.color.SBColor;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;

/** Clear the framebuffer to a solid color. */
public final class ClearCommand implements SBDrawCommand {

    private final SBColor color;

    /** SBColor-only API. */
    public ClearCommand(SBColor color) {
        this.color = (color != null) ? color : SBColor.BLACK;
    }

    /** Primary accessor. */
    public SBColor color() {
        return color;
    }

    @Override
    public String toString() {
        return "ClearCommand{argb=0x" + Integer.toHexString(color.argb()).toUpperCase() + "}";
    }
}
