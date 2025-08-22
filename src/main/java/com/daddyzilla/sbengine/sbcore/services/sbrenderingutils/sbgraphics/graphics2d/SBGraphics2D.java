package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d;

import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;


/**
 * Minimal, fast 2D renderer for SBRawImage (ARGB).
 * No AWT dependencies. All drawing writes directly into the image's pixel array.
 *
 * Features:
 *  - Solid/alpha pixel writes
 *  - Lines (Bresenham)
 *  - Rects (stroke/fill)
 *  - Circles (stroke/fill; midpoint algorithm)
 *  - Blit (copy) and alpha-blit from another SBRawImage
 *  - Nearest-neighbor scaled blit
 */
public final class SBGraphics2D {

    public enum BlendMode { 
        OVERWRITE,       // replace dest with src
        ALPHA_OVER,      // src over dest (normal)
        ALPHA_UNDER,     // src under dest (only in transparent dest areas)
        ALPHA            // src over dest but keep dest alpha unchanged
    }

    private final SBRawImage target;
    private final int[] dst;
    private final int w, h;

    private int color = 0xFFFFFFFF;               // current draw color ARGB
    private BlendMode blendMode = BlendMode.ALPHA_OVER;

    public SBGraphics2D(SBRawImage target) {
        this.target = target;
        this.dst = target.getPixels();
        this.w = target.getWidth();
        this.h = target.getHeight();
    }

    // --- Expose target metrics ---
    public int width()  { return w; }
    public int height() { return h; }
    public SBRawImage getTarget() { return target; }

    // --- State ---
    public SBGraphics2D setColor(int argb) {
        this.color = argb;
        return this;
    }

    public SBGraphics2D setBlendMode(BlendMode mode) {
        if (mode != null) this.blendMode = mode;
        return this;
    }

    public int getColor() { return color; }
    public BlendMode getBlendMode() { return blendMode; }

    // --- Clear / Fill ---
    public SBGraphics2D clearWithCurrent() {
        fillRect(0, 0, w, h);
        return this;
    }

    public SBGraphics2D clearSolid(int argb) {
        for (int i = 0; i < dst.length; i++) dst[i] = argb;
        return this;
    }

    // --- Primitives ---
    public SBGraphics2D setPixel(int x, int y) {
        if ((x | y) < 0 || x >= w || y >= h) return this;
        int idx = y * w + x;
        switch (blendMode) {
            case OVERWRITE -> dst[idx] = color;
            case ALPHA_OVER -> dst[idx] = alphaOver(color, dst[idx]);
            case ALPHA_UNDER -> dst[idx] = alphaUnder(color, dst[idx]);
            case ALPHA -> dst[idx] = alphaNoDestChange(color, dst[idx]);
        }
        return this;
    }

    public SBGraphics2D drawLine(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int err = dx + dy, e2;

        while (true) {
            setPixel(x0, y0);
            if (x0 == x1 && y0 == y1) break;
            e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
        return this;
    }

    public SBGraphics2D drawRect(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return this;
        int x2 = x + w - 1, y2 = y + h - 1;
        drawLine(x, y, x2, y);
        drawLine(x2, y, x2, y2);
        drawLine(x2, y2, x, y2);
        drawLine(x, y2, x, y);
        return this;
    }

    public SBGraphics2D fillRect(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return this;
        int x0 = Math.max(0, x), y0 = Math.max(0, y);
        int x1 = Math.min(this.w, x + w), y1 = Math.min(this.h, y + h);
        if (x0 >= x1 || y0 >= y1) return this;

        for (int yy = y0; yy < y1; yy++) {
            int off = yy * this.w + x0;
            for (int xx = x0; xx < x1; xx++) {
                switch (blendMode) {
                    case OVERWRITE -> dst[off] = color;
                    case ALPHA_OVER -> dst[off] = alphaOver(color, dst[off]);
                    case ALPHA_UNDER -> dst[off] = alphaUnder(color, dst[off]);
                    case ALPHA -> dst[off] = alphaNoDestChange(color, dst[off]);
                }
                off++;
            }
        }
        return this;
    }

    // --- Blitting ---
    public SBGraphics2D blit(SBRawImage src, int dx, int dy) {
        int sw = src.getWidth(), sh = src.getHeight();
        int x0 = Math.max(0, dx);
        int y0 = Math.max(0, dy);
        int x1 = Math.min(w, dx + sw);
        int y1 = Math.min(h, dy + sh);
        if (x0 >= x1 || y0 >= y1) return this;

        int[] spx = src.getPixels();
        int sx0 = x0 - dx;

        for (int y = y0; y < y1; y++) {
            int sy = (y - dy);
            int dstOff = y * w + x0;
            int srcOff = sy * sw + sx0;
            for (int x = x0; x < x1; x++) {
                switch (blendMode) {
                    case OVERWRITE -> dst[dstOff] = spx[srcOff];
                    case ALPHA_OVER -> dst[dstOff] = alphaOver(spx[srcOff], dst[dstOff]);
                    case ALPHA_UNDER -> dst[dstOff] = alphaUnder(spx[srcOff], dst[dstOff]);
                    case ALPHA -> dst[dstOff] = alphaNoDestChange(spx[srcOff], dst[dstOff]);
                }
                dstOff++;
                srcOff++;
            }
        }
        return this;
    }

    // --- Utils ---
    private static int alphaOver(int src, int dst) {
        int a = (src >>> 24) & 0xFF;
        if (a == 255) return src;
        if (a == 0)   return dst;

        int inv = 255 - a;
        int sr = (src >> 16) & 0xFF, sg = (src >> 8) & 0xFF, sb = src & 0xFF;
        int dr = (dst >> 16) & 0xFF, dg = (dst >> 8) & 0xFF, db = dst & 0xFF;
        int da = (dst >>> 24) & 0xFF;

        int r = (sr * a + dr * inv) / 255;
        int g = (sg * a + dg * inv) / 255;
        int b = (sb * a + db * inv) / 255;
        int outA = Math.min(255, a + (da * inv) / 255);

        return (outA << 24) | (r << 16) | (g << 8) | b;
    }

    private static int alphaUnder(int src, int dst) {
        int da = (dst >>> 24) & 0xFF;
        if (da == 255) return dst; // fully opaque dest
        if (da == 0)   return src; // dest fully transparent → use src

        // Blend src under dest: dest color dominates where opaque
        int a = (src >>> 24) & 0xFF;
        int inv = 255 - da;

        int sr = (src >> 16) & 0xFF, sg = (src >> 8) & 0xFF, sb = src & 0xFF;
        int dr = (dst >> 16) & 0xFF, dg = (dst >> 8) & 0xFF, db = dst & 0xFF;

        int r = (dr * da + sr * inv) / 255;
        int g = (dg * da + sg * inv) / 255;
        int b = (db * da + sb * inv) / 255;
        int outA = Math.min(255, da + (a * inv) / 255);

        return (outA << 24) | (r << 16) | (g << 8) | b;
    }

    private static int alphaNoDestChange(int src, int dst) {
        int a = (src >>> 24) & 0xFF;
        if (a == 0) return dst; // fully transparent src
        if (a == 255) return (dst & 0xFF000000) | (src & 0x00FFFFFF); // replace RGB only

        int inv = 255 - a;
        int sr = (src >> 16) & 0xFF, sg = (src >> 8) & 0xFF, sb = src & 0xFF;
        int dr = (dst >> 16) & 0xFF, dg = (dst >> 8) & 0xFF, db = dst & 0xFF;

        int r = (sr * a + dr * inv) / 255;
        int g = (sg * a + dg * inv) / 255;
        int b = (sb * a + db * inv) / 255;

        // Keep dest alpha as-is
        return (dst & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
        // --- Helper-backed convenience API (rounded rects & text) ---
    public SBGraphics2D fillRoundRect(int x, int y, int w, int h, int arcW, int arcH) {
        FrameworkUtils.fillRoundRect(this, x, y, w, h, arcW, arcH);
        return this;
    }

    public SBGraphics2D drawRoundRect(int x, int y, int w, int h, int arcW, int arcH) {
        FrameworkUtils.drawRoundRect(this, x, y, w, h, arcW, arcH);
        return this;
    }

    public SBGraphics2D drawString(String text, int x, int y) {
        FrameworkUtils.drawString(this, text, x, y);
        return this;
    }

    /** Set color using separate channels (0–255 each). Packs to ARGB and delegates. */
    public void setColor(int r, int g, int b, int a) {
        setColor(((a & 0xFF) << 24)
            | ((r & 0xFF) << 16)
            | ((g & 0xFF) << 8)
            |  (b & 0xFF));
    }

    /** Set opaque color with RGB channels (alpha = 255). */
    public void setColor(int r, int g, int b) {
        setColor(r, g, b, 255);
    }
}
