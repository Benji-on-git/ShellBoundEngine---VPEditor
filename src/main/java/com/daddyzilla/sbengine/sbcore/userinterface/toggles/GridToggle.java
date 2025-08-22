package com.daddyzilla.sbengine.sbcore.userinterface.toggles;
    
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.function.Consumer;

/** Show/Hide grid toggle. */
public final class GridToggle extends ToggleBase {

    private boolean value = false;
    private final Consumer<Boolean> onChange;

    public GridToggle(boolean initial, Consumer<Boolean> onChange) {
        this.label = "Grid";
        this.value = initial;
        this.onChange = onChange;
    }

    public void set(boolean v) { this.value = v; }
    public boolean get() { return value; }

    @Override public void draw(SBGraphics2D g) {
        drawPill(g, value);
    }

    @Override protected boolean onClick() {
        value = !value;
        if (onChange != null) onChange.accept(value);
        return true;
    }
}