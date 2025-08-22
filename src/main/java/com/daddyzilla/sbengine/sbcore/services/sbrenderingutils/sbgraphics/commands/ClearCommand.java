package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/** Clear the framebuffer to a solid color. */
public final class ClearCommand implements SBDrawCommand {

    private final ColorObject color;

    /** SBColor-only API. */
    public ClearCommand(ColorObject color) {
        this.color = (color != null) ? color : ColorObject.BLACK;
    }

    /** Primary accessor. */
    public ColorObject color() {
        return color;
    }

    @Override
    public String toString() {
        return "ClearCommand{argb=0x" + Integer.toHexString(color.argb()).toUpperCase() + "}";
    }
}
