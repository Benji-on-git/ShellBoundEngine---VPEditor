package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.ClearCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.DrawImageCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.DrawLineCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.FillRectCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.SetStateCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawList;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D.BlendMode;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state.SBBlendMode;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;


/** Records SBGraphics2DView-like calls into an SBDrawList (AWT-free, SBColor-native). */
public final class SBGraphics2DRecorder implements SBGraphics2DView {

    private final SBDrawList list;
    private final int w, h;

    private int argb = 0xFFFFFFFF;
    private BlendMode blend = BlendMode.ALPHA_OVER;

    public SBGraphics2DRecorder(SBDrawList list, int width, int height) {
        this.list = list;
        this.w = width;
        this.h = height;
    }

    // --- metrics
    @Override public int width()  { return w; }
    @Override public int height() { return h; }

    // --- state
    @Override public SBGraphics2DView setColor(int argb) {
        this.argb = argb;
        return this;
    }

    @Override public SBGraphics2DView setBlendMode(BlendMode mode) {
        if (mode != null && mode != this.blend) {
            this.blend = mode;
            list.add(new SetStateCommand(mapBlend(mode), null, null, null));
        }
        return this;
    }

    @Override public int getColor() { return argb; }
    @Override public BlendMode getBlendMode() { return blend; }

    // --- clear
    @Override public SBGraphics2DView clearWithCurrent() {
        list.add(new ClearCommand(ColorObject.argb(argb)));
        return this;
    }

    @Override public SBGraphics2DView clearSolid(int argb) {
        list.add(new ClearCommand(ColorObject.argb(argb)));
        return this;
    }

    // --- primitives
    @Override public SBGraphics2DView setPixel(int x, int y) {
        // Record as a 1x1 filled rect with the current color
        list.add(new FillRectCommand(x, y, 1, 1, ColorObject.argb(argb)));
        return this;
    }

    /** Thin line. */
    @Override public SBGraphics2DView drawLine(int x0, int y0, int x1, int y1) {
        list.add(new DrawLineCommand(x0, y0, x1, y1, 1.0f, ColorObject.argb(argb)));
        return this;
    }

    /** Thickness-aware line. */
    @Override public SBGraphics2DView drawLine(int x0, int y0, int x1, int y1, float thickness) {
        list.add(new DrawLineCommand(x0, y0, x1, y1, thickness <= 0f ? 1.0f : thickness, ColorObject.argb(argb)));
        return this;
    }

    @Override public SBGraphics2DView drawRect(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return this;
        int x2 = x + w - 1, y2 = y + h - 1;
        drawLine(x, y, x2, y);       // top
        drawLine(x2, y, x2, y2);     // right
        drawLine(x2, y2, x, y2);     // bottom
        drawLine(x, y2, x, y);       // left
        return this;
    }

    @Override public SBGraphics2DView fillRect(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return this;
        list.add(new FillRectCommand(x, y, w, h, ColorObject.argb(argb)));
        return this;
    }

    // --- blit
    @Override public SBGraphics2DView blit(SBRawImage src, int dx, int dy) {
        if (src == null) return this;
        long texId = list.ensureImageHandle(src);
        float sw = src.getWidth();
        float sh = src.getHeight();
        list.add(new DrawImageCommand(texId, 0, 0, sw, sh, dx, dy, sw, sh));
        return this;
    }

    // --- helpers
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

    private static SBBlendMode mapBlend(BlendMode b) {
        return switch (b) {
            case OVERWRITE   -> SBBlendMode.OPAQUE;
            case ALPHA_OVER  -> SBBlendMode.ALPHA;
            case ALPHA_UNDER -> SBBlendMode.ALPHA_UNDER;
            case ALPHA       -> SBBlendMode.PREMULTIPLIED;
        };
    }
}
