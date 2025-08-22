package com.daddyzilla.sbengine.sbcore.userinterface.toggles;

import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasMode;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import java.util.function.Consumer;

/** Cycles between Tiled and Free Draw. */
public final class CanvasModeToggle extends ToggleBase {

    private CanvasMode mode = CanvasMode.TILED;
    private final Consumer<CanvasMode> onChange;

    public CanvasModeToggle(CanvasMode initial, Consumer<CanvasMode> onChange) {
        this.mode = (initial != null ? initial : CanvasMode.TILED);
        this.onChange = onChange;
        updateLabel();
    }

    public void set(CanvasMode m) { this.mode = (m != null ? m : CanvasMode.TILED); updateLabel(); }
    public CanvasMode get() { return mode; }

    @Override public void draw(SBGraphics2D g) {
        // Use "on" color when in FREEDRAW to give visual distinction
        boolean on = (mode == CanvasMode.FREEDRAW);
        drawPill(g, on);
    }

    @Override protected boolean onClick() {
        mode = (mode == CanvasMode.TILED) ? CanvasMode.FREEDRAW : CanvasMode.TILED;
        updateLabel();
        if (onChange != null) onChange.accept(mode);
        return true;
    }

    private void updateLabel() {
        this.label = (mode == CanvasMode.TILED) ? "Canvas: Tiled" : "Canvas: Free";
    }
}