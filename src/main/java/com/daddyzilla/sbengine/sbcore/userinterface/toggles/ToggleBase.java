package com.daddyzilla.sbengine.sbcore.userinterface.toggles;

import com.daddyzilla.sbengine.sbcore.userinterface.hud.HudElement;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Common drawing/behavior for pill-like toggles & buttons. */
public abstract class ToggleBase implements HudElement {

    protected int x, y, w, h;
    protected int corner = 10;

    protected int bgOff = 0xFF2A2A2A;
    protected int bgOn  = 0xFF3A6AF6;
    protected int stroke = 0x44FFFFFF;
    protected int fg = 0xFFFFFFFF;
    protected String label = "Toggle";

    public ToggleBase setLabel(String label) { this.label = label; return this; }

    @Override public void setFrame(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
    @Override public int getPreferredWidth(int h) { return Math.max(64, h + Math.max(40, label.length()*7)); }

    @Override public boolean contains(int mx, int my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    protected void drawPill(SBGraphics2D g, boolean on) {
        g.setColor(on ? bgOn : bgOff);
        FrameworkUtils.fillRoundRect(g, x, y, w, h, corner, corner);
        g.setColor(stroke);
        FrameworkUtils.drawRoundRect(g, x, y, w, h, corner, corner);
        g.setColor(fg);
        FrameworkUtils.drawString(g, label, x + 10, y + h/2 + 4);
    }

    /** Called when left-click happens on this element. Return true if handled. */
    protected abstract boolean onClick();

    @Override public boolean onMouseDown(int mx, int my, int button) {
        if (button != 0) return contains(mx, my); // swallow non-left clicks if over element
        return onClick();
    }
}
