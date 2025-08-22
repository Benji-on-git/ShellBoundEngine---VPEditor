package com.daddyzilla.sbengine.sbcore.userinterface.hud;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Minimal interface every HUD element implements. */
public interface HudElement {
    void setFrame(int x, int y, int w, int h);
    int  getPreferredWidth(int h);
    void draw(SBGraphics2D g);
    boolean contains(int mx, int my);
    boolean onMouseDown(int mx, int my, int button);
}
