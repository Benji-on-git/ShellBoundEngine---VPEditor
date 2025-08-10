package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics;

/** Adapts your existing SBGraphics2D to the SBGraphics2DView interface (immediate mode). */
public final class SBImmediateGraphics2DAdapter implements SBGraphics2DView {

    private final SBGraphics2D g;

    public SBImmediateGraphics2DAdapter(SBGraphics2D g) { this.g = g; }

    @Override public int width()  { return g.width(); }
    @Override public int height() { return g.height(); }

    @Override public SBGraphics2DView setColor(int argb) { g.setColor(argb); return this; }
    @Override public SBGraphics2DView setBlendMode(SBGraphics2D.BlendMode mode) { g.setBlendMode(mode); return this; }
    @Override public int getColor() { return g.getColor(); }
    @Override public SBGraphics2D.BlendMode getBlendMode() { return g.getBlendMode(); }

    @Override public SBGraphics2DView clearWithCurrent() { g.clearWithCurrent(); return this; }
    @Override public SBGraphics2DView clearSolid(int argb) { g.clearSolid(argb); return this; }

    @Override public SBGraphics2DView setPixel(int x, int y) { g.setPixel(x,y); return this; }
    @Override public SBGraphics2DView drawLine(int x0, int y0, int x1, int y1) { g.drawLine(x0,y0,x1,y1); return this; }
    @Override public SBGraphics2DView drawRect(int x, int y, int w, int h) { g.drawRect(x,y,w,h); return this; }
    @Override public SBGraphics2DView fillRect(int x, int y, int w, int h) { g.fillRect(x,y,w,h); return this; }

    @Override public SBGraphics2DView blit(SBRawImage src, int dx, int dy) { g.blit(src,dx,dy); return this; }
}
