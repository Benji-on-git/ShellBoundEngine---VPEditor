package com.daddyzilla.sbengine.sbcore.NEWsbgpu;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.*;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWcommands.*;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate.*;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBGraphics2D.BlendMode;

import java.util.List;

/**
 * Replays a NewSBDrawList into a software SBRawImage using SBGraphics2D.
 * Call setTarget(...) each frame (or once if static).
 */
public final class NEWSBSoftwareBackend implements NEWSBGPUBackend {

    private volatile int width, height;
    private volatile NewSBDrawList lastFrame;
    private volatile SBRawImage target;

    // --- RHI (context methods are no-ops for software) ---
    @Override public void initContext(long windowHandle, int width, int height) { this.width = width; this.height = height; }
    @Override public void resize(int width, int height) { this.width = width; this.height = height; }
    @Override public void submit(NewSBDrawList list) { this.lastFrame = list; }
    @Override public void present() {
        if (target == null || lastFrame == null) return;
        replay(lastFrame, target);
    }
    @Override public void dispose() { /* no-op */ }

    // --- Software specifics ---
    public void setTarget(SBRawImage target) { this.target = target; }

    private static void replay(NewSBDrawList list, SBRawImage dst) {
        SBGraphics2D g = new SBGraphics2D(dst);
        // default state
        g.setBlendMode(BlendMode.ALPHA_OVER).setColor(0xFFFFFFFF);

        List<NewSBDrawCommand> cmds = list.commands();
        for (NewSBDrawCommand c : cmds) {
            if (c instanceof NEWClearCommand cc) {
                g.clearSolid(rgbaFToARGB(cc.r, cc.g, cc.b, cc.a));
            } else if (c instanceof NEWFillRectCommand fr) {
                if (fr.rgbaOverride != null) g.setColor(rgbaFToARGB(fr.rgbaOverride));
                g.fillRect((int)fr.x, (int)fr.y, (int)fr.w, (int)fr.h);
            } else if (c instanceof NewDrawLineCommand dl) {
                if (dl.rgbaOverride != null) g.setColor(rgbaFToARGB(dl.rgbaOverride));
                g.drawLine((int)dl.x1, (int)dl.y1, (int)dl.x2, (int)dl.y2);
            } else if (c instanceof NEWSetStateCommand st) {
                if (st.blendMode != null) g.setBlendMode(mapBlend(st.blendMode));
                // tint/scissor/transform ignored in software for now; add as needed
            } else if (c instanceof NewDrawImageCommand di) {
                SBRawImage src = list.getImage(di.textureId);
                if (src == null) continue;
                if ((int)di.dw == (int)di.sw && (int)di.dh == (int)di.sh) {
                    g.blit(src, (int)di.dx, (int)di.dy);
                } else {
                    blitNearestScaled(src, dst, (int)di.dx, (int)di.dy, (int)di.dw, (int)di.dh);
                }
            }
        }
    }

    private static SBGraphics2D.BlendMode mapBlend(NewSBBlendMode m) {
        return switch (m) {
            case OPAQUE       -> BlendMode.OVERWRITE;
            case ALPHA        -> BlendMode.ALPHA_OVER;
            case ALPHA_UNDER  -> BlendMode.ALPHA_UNDER;
            case PREMULTIPLIED-> BlendMode.ALPHA;
            case ADDITIVE     -> BlendMode.ALPHA_OVER; // simple fallback
            case MULTIPLY     -> BlendMode.ALPHA_OVER; // simple fallback
        };
    }

    private static int rgbaFToARGB(float r, float g, float b, float a) {
        int R = Math.min(255, Math.max(0, (int)(r*255f + 0.5f)));
        int G = Math.min(255, Math.max(0, (int)(g*255f + 0.5f)));
        int B = Math.min(255, Math.max(0, (int)(b*255f + 0.5f)));
        int A = Math.min(255, Math.max(0, (int)(a*255f + 0.5f)));
        return (A<<24)|(R<<16)|(G<<8)|B;
    }
    private static int rgbaFToARGB(float[] rgba) { return rgbaFToARGB(rgba[0], rgba[1], rgba[2], rgba[3]); }

    /** Simple nearest-neighbor scale into dst at (dx,dy) with (dw,dh). Clipped to dst bounds. */
    private static void blitNearestScaled(SBRawImage src, SBRawImage dst, int dx, int dy, int dw, int dh) {
        if (dw <= 0 || dh <= 0) return;
        int sw = src.getWidth(), sh = src.getHeight();
        int[] spx = src.getPixels();
        int[] dpx = dst.getPixels();

        int W = dst.getWidth(), H = dst.getHeight();

        // clip dest rect
        int x0 = Math.max(0, dx);
        int y0 = Math.max(0, dy);
        int x1 = Math.min(W, dx + dw);
        int y1 = Math.min(H, dy + dh);
        if (x0 >= x1 || y0 >= y1) return;

        // fixed-point stepping
        int stepX = (int)((sw << 16) / (float)dw);
        int stepY = (int)((sh << 16) / (float)dh);
        int srcY = 0;
        for (int y = 0; y < (y1 - y0); y++) {
            int sy = (srcY >> 16);
            int rowOff = (y0 + y) * W + x0;
            int srcX = 0;
            for (int x = 0; x < (x1 - x0); x++) {
                int sx = (srcX >> 16);
                dpx[rowOff + x] = spx[sy * sw + sx]; // OVERWRITE for speed; you can blend if needed
                srcX += stepX;
            }
            srcY += stepY;
        }
    }
}
