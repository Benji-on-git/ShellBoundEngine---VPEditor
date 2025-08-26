package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge;

import java.util.ArrayDeque;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.graphics2d.SBGraphics2D;

/**
 * CPU fallback for Renderer2D. Renders into an internal SBRawImage framebuffer using SBGraphics2D.
 * Notes:
 *  - Supports pushClip/popClip (intersecting rects).
 *  - fillRect is clipped to the clip stack.
 *  - blit() supports nearest-neighbor scaling, clipping and ARGB tint with alpha-over.
 *  - end() is a no-op; call getFrameImage() to present the final SBRawImage.
 */
public final class SoftwareRenderer2D implements Renderer2D {
    private RawImage framebuffer;
    private SBGraphics2D g;
    private int fbW, fbH;

    private final ArrayDeque<int[]> clipStack = new ArrayDeque<>();

    @Override
    public void begin(int fbW, int fbH) {
        this.fbW = Math.max(1, fbW);
        this.fbH = Math.max(1, fbH);
        if (framebuffer == null || framebuffer.getWidth() != this.fbW || framebuffer.getHeight() != this.fbH) {
            framebuffer = new RawImage(this.fbW, this.fbH, 0x00000000);
            g = new SBGraphics2D(framebuffer);
        }
        clipStack.clear();
    }

    @Override
    public void clear(int argb) {
        g.clearSolid(argb);
    }

    @Override
    public void pushClip(int x, int y, int w, int h) {
        int[] r = new int[]{x, y, w, h};
        if (!clipStack.isEmpty()) r = intersect(clipStack.peekLast(), r);
        r = clampToFB(r);
        clipStack.addLast(r);
    }

    @Override
    public void popClip() {
        if (!clipStack.isEmpty()) clipStack.removeLast();
    }

    @Override
    public void fillRect(int x, int y, int w, int h, int argb) {
        int[] r = new int[]{x, y, w, h};
        if (!clipStack.isEmpty()) r = intersect(clipStack.peekLast(), r);
        r = clampToFB(r);
        if (r[2] <= 0 || r[3] <= 0) return;
        g.setColor(argb).fillRect(r[0], r[1], r[2], r[3]);
    }

    @Override
    public void blit(RawImage src, int dx, int dy, int dw, int dh, int tintARGB) {
        if (src == null || dw <= 0 || dh <= 0) return;

        // Destination rect
        int[] D = new int[]{dx, dy, dw, dh};
        if (!clipStack.isEmpty()) D = intersect(clipStack.peekLast(), D);
        D = clampToFB(D);
        if (D[2] <= 0 || D[3] <= 0) return;

        // NN scale with clipping + tint + alpha-over
        final int sw = src.getWidth(), sh = src.getHeight();
        final int[] spx = src.getPixels();
        final int[] dpx = framebuffer.getPixels();

        // Tint channels in 0..255
        int ta = (tintARGB >>> 24) & 0xFF;
        int tr = (tintARGB >>> 16) & 0xFF;
        int tg = (tintARGB >>>  8) & 0xFF;
        int tb =  tintARGB         & 0xFF;

        // Map dest->src using fixed-point to avoid per-pixel float ops
        // sx = ((x - dx) / dw) * sw;
        // sy = ((y - dy) / dh) * sh;
        final long sxStep = (long) sw * (1L << 32) / Math.max(1, dw);
        final long syStep = (long) sh * (1L << 32) / Math.max(1, dh);
        long sy0 = ((long) (D[1] - dy) * (1L << 32)) * sh / Math.max(1, dh);
        for (int y = 0; y < D[3]; y++) {
            int sy = (int) (sy0 >>> 32);
            if (sy < 0) sy = 0; else if (sy >= sh) sy = sh - 1;
            long sx0 = ((long) (D[0] - dx) * (1L << 32)) * sw / Math.max(1, dw);
            int dstOff = (D[1] + y) * fbW + D[0];
            for (int x = 0; x < D[2]; x++) {
                int sx = (int) (sx0 >>> 32);
                if (sx < 0) sx = 0; else if (sx >= sw) sx = sw - 1;
                int sp = spx[sy * sw + sx];

                // Apply tint in straight-alpha space
                int sa = (sp >>> 24) & 0xFF; if (sa == 0) { dstOff++; sx0 += sxStep; continue; }
                int sr = (sp >>> 16) & 0xFF;
                int sg = (sp >>>  8) & 0xFF;
                int sb =  sp         & 0xFF;

                int ra = (sa * ta + 127) / 255;
                int rr = (sr * tr + 127) / 255;
                int rg = (sg * tg + 127) / 255;
                int rb = (sb * tb + 127) / 255;

                int dp = dpx[dstOff];
                dpx[dstOff] = alphaOver((ra << 24) | (rr << 16) | (rg << 8) | rb, dp);

                dstOff++;
                sx0 += sxStep;
            }
            sy0 += syStep;
        }
    }

    @Override
    public void end() {
        // no-op; call getFrameImage() to fetch the rendered frame
    }

    /** Access the rendered CPU frame. You can blit this via GPU or save to disk. */
    public RawImage getFrameImage() { return framebuffer; }

    // ---- helpers ----
    private int[] clampToFB(int[] r) {
        int x = Math.max(0, Math.min(r[0], fbW));
        int y = Math.max(0, Math.min(r[1], fbH));
        int x1 = Math.max(0, Math.min(x + Math.max(0, r[2]), fbW));
        int y1 = Math.max(0, Math.min(y + Math.max(0, r[3]), fbH));
        return new int[]{x, y, Math.max(0, x1 - x), Math.max(0, y1 - y)};
    }

    private static int[] intersect(int[] a, int[] b) {
        int ax=a[0], ay=a[1], aw=a[2], ah=a[3];
        int bx=b[0], by=b[1], bw=b[2], bh=b[3];
        int x0 = Math.max(ax, bx);
        int y0 = Math.max(ay, by);
        int x1 = Math.min(ax + aw, bx + bw);
        int y1 = Math.min(ay + ah, by + bh);
        return new int[]{x0, y0, Math.max(0, x1 - x0), Math.max(0, y1 - y0)};
    }

    private static int alphaOver(int src, int dst) {
        int sa = (src >>> 24) & 0xFF;
        if (sa == 255) return src;
        if (sa == 0)   return dst;

        int sr = (src >>> 16) & 0xFF, sg = (src >>> 8) & 0xFF, sb = src & 0xFF;
        int da = (dst >>> 24) & 0xFF, dr = (dst >>> 16) & 0xFF, dg = (dst >>> 8) & 0xFF, db = dst & 0xFF;

        int inv = 255 - sa;
        int r = (sr * sa + dr * inv) / 255;
        int g = (sg * sa + dg * inv) / 255;
        int b = (sb * sa + db * inv) / 255;
        int a = Math.min(255, sa + (da * inv) / 255);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
