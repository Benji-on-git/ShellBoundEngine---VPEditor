package com.daddyzilla.sbengine.sbcore.services.sbgpu.gpurenderers;

import static com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawAccess.*;

import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.ClearCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.DrawImageCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.DrawLineCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.FillRectCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.SetStateCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawList;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D.BlendMode;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state.SBBlendMode;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;


/**
 * Replays a SBDrawList into a software SBRawImage using SBGraphics2D.
 * Call setTarget(...) each frame (or once if static).
 */
public final class SBSoftwareBackend implements SBGPUBackend {

    private volatile int width, height;
    private volatile SBDrawList lastFrame;
    private volatile SBRawImage target;

    // --- RHI (context methods are no-ops for software) ---
    @Override public void initContext(long windowHandle, int width, int height) { this.width = width; this.height = height; }
    @Override public void resize(int width, int height) { this.width = width; this.height = height; }
    @Override public void submit(SBDrawList list) { this.lastFrame = list; }
    @Override public void present() {
        if (target == null || lastFrame == null) return;
        replay(lastFrame, target);
    }
    @Override public void dispose() { /* no-op */ }

    // --- Software specifics ---
    public void setTarget(SBRawImage target) { this.target = target; }

    private static void replay(SBDrawList list, SBRawImage dst) {
        SBGraphics2D g = new SBGraphics2D(dst);
        // default state
        g.setBlendMode(BlendMode.ALPHA_OVER).setColor(0xFFFFFFFF);

        List<SBDrawCommand> cmds = list.commands();
        for (SBDrawCommand c : cmds) {
            if (c instanceof ClearCommand cc) {
                g.clearSolid(cc.color().argb());

            } else if (c instanceof FillRectCommand fr) {
                var r = rect(fr);
                ColorObject col = r.color();
                if (col != null) g.setColor(col.argb());
                g.fillRect((int) r.x(), (int) r.y(), (int) r.width(), (int) r.height());

            } else if (c instanceof DrawLineCommand dl) {
                var l = line(dl);
                ColorObject col = l.color();
                if (col != null) g.setColor(col.argb());
                g.drawLine((int) l.x0(), (int) l.y0(), (int) l.x1(), (int) l.y1());

            } else if (c instanceof SetStateCommand st) {
                if (st.blendMode != null) g.setBlendMode(mapBlend(st.blendMode));
                // tint/scissor/transform ignored in software for now; add as needed

            } else if (c instanceof DrawImageCommand di) {
                SBRawImage src = list.getImage(di.textureId);
                if (src == null) continue;
                if ((int) di.dw == (int) di.sw && (int) di.dh == (int) di.sh) {
                    g.blit(src, (int) di.dx, (int) di.dy);
                } else {
                    blitNearestScaled(src, dst, (int) di.dx, (int) di.dy, (int) di.dw, (int) di.dh);
                }
            }
        }
    }

    private static SBGraphics2D.BlendMode mapBlend(SBBlendMode m) {
        return switch (m) {
            case OPAQUE        -> BlendMode.OVERWRITE;
            case ALPHA         -> BlendMode.ALPHA_OVER;
            case ALPHA_UNDER   -> BlendMode.ALPHA_UNDER;
            case PREMULTIPLIED -> BlendMode.ALPHA;
            case ADDITIVE      -> BlendMode.ALPHA_OVER; // simple fallback
            case MULTIPLY      -> BlendMode.ALPHA_OVER; // simple fallback
        };
    }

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
