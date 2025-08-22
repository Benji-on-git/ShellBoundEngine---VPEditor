package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/** Status bar HUD (AWT/Swing-free). */
public final class VPStatusBarPanel implements CoreRenderable2D {

    private static final int COL_BG     = ColorObject.argb(0xFF2A2A2A).argb();
    private static final int COL_BORDER = ColorObject.argb(0xFF3A3A3A).argb();
    private static final int COL_TEXT   = ColorObject.argb(0xFFEFEFEF).argb();

    @SuppressWarnings("unused")
    private final VPManager vp;

    private int x = 0, y = 0, w = 320, h = 22;
    private String status = "Ready";

    public VPStatusBarPanel(VPManager vpManager) { this.vp = vpManager; }

    public VPStatusBarPanel at(int x, int y){ this.x=x; this.y=y; return this; }
    public VPStatusBarPanel size(int w, int h){ this.w=w; this.h=h; return this; }
    public void setStatus(String s){ this.status = (s!=null? s : ""); }

    @Override
    public void render(SBGraphics2D g, CoreCameraContract camera) {
        g.setColor(COL_BG).fillRect(x, y, w, h);
        g.setColor(COL_BORDER).drawRect(x, y, w, h);
        // crude text tick – replace with SBTextRenderer if you like
        int len = Math.min(w - 16, Math.max(24, status.length() * 4));
        g.setColor(COL_TEXT).drawLine(x + 8, y + h/2, x + 8 + len, y + h/2);
    }

    @Override public IntRect2D getBounds() { return new IntRect2D(x, y, w, h); }
    @Override public boolean contains(int gx, int gy) { return gx>=x && gx<x+w && gy>=y && gy<y+h; }
    @Override public float getX() { return (float) x; }
    @Override public float getY() { return (float) y; }
    @Override public CoreRenderable2D clone() { return this; }
}
