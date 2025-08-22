package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/**
 * Minimal graphics API shared by immediate (SBGraphics2D) and recorder backends.
 * Int ARGB remains the low-level state format; SBColor is the single-source convenience.
 *
 * Updates:
 * - Line thickness is a required capability (no more default no-op).
 * - SBColor overloads delegate to the int versions.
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

    // ---- SBColor convenience (delegates to ARGB versions) ----
    default SBGraphics2DView setColor(ColorObject color) {
        return setColor(color.argb());
    }

    // clear/fill
    SBGraphics2DView clearWithCurrent();
    SBGraphics2DView clearSolid(int argb);

    // SBColor convenience
    default SBGraphics2DView clearSolid(ColorObject color) {
        return clearSolid(color.argb());
    }

    // primitives
    SBGraphics2DView setPixel(int x, int y);

    /** Thin line (thickness = 1). */
    default SBGraphics2DView drawLine(int x0, int y0, int x1, int y1) {
        return drawLine(x0, y0, x1, y1, 1.0f);
    }

    /** Required: backends must support thickness. */
    SBGraphics2DView drawLine(int x0, int y0, int x1, int y1, float thickness);

    SBGraphics2DView drawRect(int x, int y, int w, int h);
    SBGraphics2DView fillRect(int x, int y, int w, int h);

    // ---- Per-primitive SBColor convenience ----
    default SBGraphics2DView drawLine(int x0, int y0, int x1, int y1, ColorObject color) {
        setColor(color);
        return drawLine(x0, y0, x1, y1, 1.0f);
    }

    default SBGraphics2DView drawLine(int x0, int y0, int x1, int y1, float thickness, ColorObject color) {
        setColor(color);
        return drawLine(x0, y0, x1, y1, thickness);
    }

    default SBGraphics2DView fillRect(int x, int y, int w, int h, ColorObject color) {
        setColor(color);
        return fillRect(x, y, w, h);
    }

    // blit
    SBGraphics2DView blit(SBRawImage src, int dx, int dy);
}
