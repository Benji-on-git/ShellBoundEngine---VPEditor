package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWcommands.*;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate.*;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBGraphics2D.BlendMode;

/** Records SBGraphics2DView-like calls into a NewSBDrawList. */
public final class NewSBGraphics2DRecorder implements SBGraphics2DView {

    private final NewSBDrawList list;
    private final int w, h;

    private int argb = 0xFFFFFFFF;
    private BlendMode blend = BlendMode.ALPHA_OVER;

    public NewSBGraphics2DRecorder(NewSBDrawList list, int width, int height) {
        this.list = list;
        this.w = width; this.h = height;
    }

    @Override public int width()  { return w; }
    @Override public int height() { return h; }

    // --- state
    @Override public SBGraphics2DView setColor(int argb) { this.argb = argb; return this; }

    @Override public SBGraphics2DView setBlendMode(BlendMode mode) {
        if (mode != null && mode != this.blend) {
            this.blend = mode;
            list.add(new NEWSetStateCommand(mapBlend(mode), null, null, null));
        }
        return this;
    }

    @Override public int getColor() { return argb; }
    @Override public BlendMode getBlendMode() { return blend; }

    // --- clear/fill
    @Override public SBGraphics2DView clearWithCurrent() {
        float[] c = argbToRgbaFloats(argb);
        list.add(new NEWClearCommand(c[0], c[1], c[2], c[3]));
        return this;
    }

    @Override public SBGraphics2DView clearSolid(int argb) {
        float[] c = argbToRgbaFloats(argb);
        list.add(new NEWClearCommand(c[0], c[1], c[2], c[3]));
        return this;
    }

    // --- primitives
    @Override public SBGraphics2DView setPixel(int x, int y) { return fillRect(x, y, 1, 1); }

    @Override public SBGraphics2DView drawLine(int x0, int y0, int x1, int y1) {
        list.add(new NewDrawLineCommand(x0, y0, x1, y1, 1f, argbToRgbaFloats(argb)));
        return this;
    }

    @Override public SBGraphics2DView drawRect(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return this;
        int x2 = x + w - 1, y2 = y + h - 1;
        drawLine(x, y, x2, y);
        drawLine(x2, y, x2, y2);
        drawLine(x2, y2, x, y2);
        drawLine(x, y2, x, y);
        return this;
    }

    @Override public SBGraphics2DView fillRect(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return this;
        list.add(new NEWFillRectCommand(x, y, w, h, argbToRgbaFloats(argb)));
        return this;
    }

    // --- blit
    @Override public SBGraphics2DView blit(SBRawImage src, int dx, int dy) {
        if (src == null) return this;
        long texId = list.ensureImageHandle(src);
        float sw = src.getWidth();
        float sh = src.getHeight();
        list.add(new NewDrawImageCommand(texId, 0, 0, sw, sh, dx, dy, sw, sh));
        return this;
    }

    // --- helpers
    private static NewSBBlendMode mapBlend(BlendMode b) {
        return switch (b) {
            case OVERWRITE   -> NewSBBlendMode.OPAQUE;
            case ALPHA_OVER  -> NewSBBlendMode.ALPHA;
            case ALPHA_UNDER -> NewSBBlendMode.ALPHA_UNDER;
            case ALPHA       -> NewSBBlendMode.PREMULTIPLIED;
        };
    }
    private static float[] argbToRgbaFloats(int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255f;
        float r = ((argb >>> 16) & 0xFF) / 255f;
        float g = ((argb >>>  8) & 0xFF) / 255f;
        float b = ((argb       ) & 0xFF) / 255f;
        return new float[]{r,g,b,a};
    }
}
