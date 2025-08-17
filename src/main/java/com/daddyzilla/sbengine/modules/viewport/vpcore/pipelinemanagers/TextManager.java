package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBBitmapSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbtextrenderer.SBTextRenderer;

/**
 * Viewport-level text facade that centralizes SBTextRenderer usage (bitmap-only).
 * - No AWT. Draws into SBRawImage via SBGraphics2D.
 * - Provides consistent defaults (scale, color), alignment helpers,
 *   and "y-as-center" convenience used by panels.
 */
public final class TextManager {
    private int defaultScale = 2;              // good UI size with HUD_5x7 (PIXEL_SIZE=2)
    private int defaultColor = 0xFFEFEFEF;     // light gray

    public TextManager() {
        // Set sane engine-wide defaults (tweak if you like)
        SBTextRenderer.setPixelSize(2);        // each bitmap pixel is 2x2 screen pixels
        SBTextRenderer.setSpacing(1);          // 1 bitmap-pixel of horizontal spacing
        SBTextRenderer.setLineSpacingPixels(0);
    }

    // ---------- configuration ----------
    public void setDefaults(int scale, int argb) {
        if (scale > 0) this.defaultScale = scale;
        this.defaultColor = argb;
    }
    public void setBitmapSet(SBBitmapSet set) { SBTextRenderer.setBitmapSet(set); }
    public int  getDefaultScale()             { return defaultScale; }
    public int  getDefaultColor()             { return defaultColor; }

    // ---------- measure ----------
    /** Returns {width, height} in pixels at given scale. */
    public int[] measure(String text, int scale) { return SBTextRenderer.measure(text, scale); }
    public int[] measure(String text)            { return SBTextRenderer.measure(text, defaultScale); }

    // ---------- draw (basic) ----------
    public void draw(SBRawImage dst, int x, int y, String text) {
        draw(dst, x, y, text, defaultScale, defaultColor, false);
    }
    public void draw(SBRawImage dst, int x, int y, String text, int scale, int argb) {
        draw(dst, x, y, text, scale, argb, false);
    }

    /**
     * Draw text; if centerY=true, the provided y is treated as the vertical center of the text block.
     */
    public void draw(SBRawImage dst, int x, int y, String text, int scale, int argb, boolean centerY) {
        if (dst == null || text == null || text.isEmpty() || scale <= 0) return;
        SBGraphics2D g = new SBGraphics2D(dst);
        int ty = y;
        if (centerY) {
            int[] m = SBTextRenderer.measure(text, scale);
            ty = y - (m[1] / 2);
        }
        SBTextRenderer.drawText(g, text, x, ty, scale, argb);
    }

    /** Convenience: draw with Y centered (used by list rows with a vertical midline). */
    public void drawYCentered(SBRawImage dst, int x, int centerY, String text) {
        draw(dst, x, centerY, text, defaultScale, defaultColor, true);
    }
    public void drawYCentered(SBRawImage dst, int x, int centerY, String text, int scale, int argb) {
        draw(dst, x, centerY, text, scale, argb, true);
    }

    // ---------- rect & wrapped helpers ----------
    public void drawInRect(SBRawImage dst, int x, int y, int w, int h,
                           String text, int scale, int argb,
                           SBTextRenderer.HAlign ha, SBTextRenderer.VAlign va) {
        if (dst == null || text == null || scale <= 0) return;
        SBGraphics2D g = new SBGraphics2D(dst);
        SBTextRenderer.drawTextInRect(g, text, x, y, w, h, scale, argb, ha, va);
    }

    public int drawWrapped(SBRawImage dst, int x, int y, int maxWidth, String text, int scale, int argb) {
        if (dst == null || text == null || scale <= 0) return 0;
        SBGraphics2D g = new SBGraphics2D(dst);
        return SBTextRenderer.drawWrapped(g, text, x, y, maxWidth, scale, argb);
    }
}
