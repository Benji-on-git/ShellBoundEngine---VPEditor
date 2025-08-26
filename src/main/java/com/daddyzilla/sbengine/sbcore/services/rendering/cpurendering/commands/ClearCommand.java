package com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.commands;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.CoreDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.systemcolor.ColorObject;

/** Clear the framebuffer to a solid color. */
public final class ClearCommand implements CoreDrawCommand {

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
