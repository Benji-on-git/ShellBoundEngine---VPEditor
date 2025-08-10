package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics;

/**
 * Minimal graphics API shared by both immediate (SBGraphics2D) and recorder backends.
 * Keep this tiny and stable so SceneGraph/Renderable can depend on it.
 */
public interface SBGraphics2DView {

    // metrics
    int width();
    int height();

    // state
    SBGraphics2DView setColor(int argb);
    SBGraphics2DView setBlendMode(SBGraphics2D.BlendMode mode);
    int getColor();
    SBGraphics2D.BlendMode getBlendMode();

    // clear/fill
    SBGraphics2DView clearWithCurrent();
    SBGraphics2DView clearSolid(int argb);

    // primitives
    SBGraphics2DView setPixel(int x, int y);
    SBGraphics2DView drawLine(int x0, int y0, int x1, int y1);
    SBGraphics2DView drawRect(int x, int y, int w, int h);
    SBGraphics2DView fillRect(int x, int y, int w, int h);

    // blit
    SBGraphics2DView blit(SBRawImage src, int dx, int dy);
}
