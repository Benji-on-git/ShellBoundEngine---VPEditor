package com.daddyzilla.sbengine.sbcore.userinterface.toggles;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Zoom-to-fit button (stateless). */
public final class FitButton extends ToggleBase {

    private final Runnable onAction;

    public FitButton(Runnable onAction) {
        this.label = "Fit";
        this.onAction = onAction;
        // use the "off" styling always
        this.bgOn = this.bgOff;
    }

    @Override public void draw(SBGraphics2D g) {
        drawPill(g, false);
    }

    @Override protected boolean onClick() {
        if (onAction != null) onAction.run();
        return true;
    }
}
