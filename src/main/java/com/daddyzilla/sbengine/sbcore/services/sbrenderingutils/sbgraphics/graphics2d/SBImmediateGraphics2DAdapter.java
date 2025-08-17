package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

/**
 * Adapts immediate SBGraphics2D to the SBGraphics2DView interface.
 * Provides a thickness fallback by drawing multiple offset thin lines.
 */
public final class SBImmediateGraphics2DAdapter implements SBGraphics2DView {

    private final SBGraphics2D g;

    public SBImmediateGraphics2DAdapter(SBGraphics2D g) {
        if (g == null) throw new IllegalArgumentException("SBGraphics2D == null");
        this.g = g;
    }

    // --- metrics ---
    @Override public int width()  { return g.width(); }
    @Override public int height() { return g.height(); }

    // --- state ---
    @Override public SBGraphics2DView setColor(int argb) { g.setColor(argb); return this; }
    @Override public SBGraphics2DView setBlendMode(SBGraphics2D.BlendMode mode) { g.setBlendMode(mode); return this; }
    @Override public int getColor() { return g.getColor(); }
    @Override public SBGraphics2D.BlendMode getBlendMode() { return g.getBlendMode(); }

    // --- clear/fill ---
    @Override public SBGraphics2DView clearWithCurrent() { g.clearSolid(g.getColor()); return this; }
    @Override public SBGraphics2DView clearSolid(int argb){ g.clearSolid(argb); return this; }

    // --- primitives ---
    @Override public SBGraphics2DView setPixel(int x, int y) {
        // immediate fallback: 1x1 fill
        g.fillRect(x, y, 1, 1);
        return this;
    }

    /** Thin line (delegates to underlying immediate). */
    @Override public SBGraphics2DView drawLine(int x0, int y0, int x1, int y1) {
        g.drawLine(x0, y0, x1, y1);
        return this;
    }

    /**
     * Thickness-aware line. If thickness <= 1, falls back to single-pixel line.
     * Otherwise draws multiple parallel thin lines offset along the perpendicular.
     */
    @Override
    public SBGraphics2DView drawLine(int x0, int y0, int x1, int y1, float thickness) {
        if (thickness <= 1.0f) {
            g.drawLine(x0, y0, x1, y1);
            return this;
        }

        final int dx = x1 - x0;
        final int dy = y1 - y0;
        final double len = Math.hypot(dx, dy);

        if (len == 0.0) {
            // Degenerate: draw a square "dot" roughly thickness x thickness
            final int t = Math.max(1, Math.round(thickness));
            final int half = t / 2;
            g.fillRect(x0 - half, y0 - half, t, t);
            return this;
        }

        // Perpendicular unit vector
        final double nx = -(double)dy / len;
        final double ny =  (double)dx / len;

        final int t = Math.max(1, Math.round(thickness));
        final int half = t / 2;

        // Centered offsets: e.g., t=3 -> {-1,0,1}; t=4 -> {-2,-1,0,1}
        final int start = -half;
        for (int i = 0; i < t; i++) {
            final int o = start + i;
            final int offX = (int)Math.round(nx * o);
            final int offY = (int)Math.round(ny * o);
            g.drawLine(x0 + offX, y0 + offY, x1 + offX, y1 + offY);
        }
        return this;
    }

    @Override public SBGraphics2DView drawRect(int x, int y, int w, int h) { g.drawRect(x, y, w, h); return this; }
    @Override public SBGraphics2DView fillRect(int x, int y, int w, int h) { g.fillRect(x, y, w, h); return this; }

    // --- blit ---
    @Override public SBGraphics2DView blit(SBRawImage src, int dx, int dy) { g.blit(src, dx, dy); return this; }

    // Optional: expose underlying immediate renderer
    public SBGraphics2D delegate() { return g; }
}
