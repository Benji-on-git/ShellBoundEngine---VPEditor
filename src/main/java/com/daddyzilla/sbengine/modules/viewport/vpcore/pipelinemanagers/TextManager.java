package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;

/**
 * Viewport-level text facade (bitmap-only) with no direct dependency on sbtext classes.
 * - Accepts any framebuffer-like target; SBAccess creates the graphics via "g2d".
 * - Centralizes defaults (scale, color) and common draw helpers.
 */
public final class TextManager {
    private int defaultScale = 2;          // HUD-friendly default
    private int defaultColor = 0xFFEFEFEF; // light gray

    public TextManager() {
        // Route all config via SBAccess
        SBAccess.call("text.setPixelSize",         2); // each bitmap pixel = 2x2 screen px
        SBAccess.call("text.setSpacing",           1); // 1 bitmap-pixel horizontal spacing
        SBAccess.call("text.setLineSpacingPixels", 0);
    }

    // ---------- configuration ----------
    public void setDefaults(int scale, int argb) {
        if (scale > 0) this.defaultScale = scale;
        this.defaultColor = argb;
    }

    /** Accepts the engine’s bitmap set object (kept as Object to avoid imports). */
    public void setBitmapSet(Object bitmapSet) {
        if (bitmapSet != null) SBAccess.call("text.setBitmapSet", bitmapSet);
    }

    public int  getDefaultScale() { return defaultScale; }
    public int  getDefaultColor() { return defaultColor; }

    // ---------- measure ----------
    /** Returns {width, height} in pixels at given scale. */
    public int[] measure(String text, int scale) {
        return SBAccess.use(int[].class, "text.measure", text == null ? "" : text, scale);
    }
    public int[] measure(String text) { return measure(text, defaultScale); }

    // ---------- draw (basic) ----------
    public void draw(Object dst, int x, int y, String text) {
        draw(dst, x, y, text, defaultScale, defaultColor, false);
    }
    public void draw(Object dst, int x, int y, String text, int scale, int argb) {
        draw(dst, x, y, text, scale, argb, false);
    }

    /**
     * Draw text; if centerY=true, the provided y is treated as the vertical center of the text block.
     */
    public void draw(Object dst, int x, int y, String text, int scale, int argb, boolean centerY) {
        if (dst == null || text == null || text.isEmpty() || scale <= 0) return;

        Object g = SBAccess.use("g2d", dst); // ImageRegistry exposes "g2d.from" as "g2d"
        int ty = y;
        if (centerY) {
            int[] m = measure(text, scale);
            ty = y - (m[1] / 2);
        }
        SBAccess.call("text.draw", g, text, x, ty, scale, argb);
    }

    /** Convenience: draw with Y centered (used by list rows with a vertical midline). */
    public void drawYCentered(Object dst, int x, int centerY, String text) {
        draw(dst, x, centerY, text, defaultScale, defaultColor, true);
    }
    public void drawYCentered(Object dst, int x, int centerY, String text, int scale, int argb) {
        draw(dst, x, centerY, text, scale, argb, true);
    }

    // ---------- rect & wrapped helpers ----------
    /**
     * ha/va can be enum instances or strings: "left|center|right", "top|middle|bottom".
     */
    public void drawInRect(Object dst, int x, int y, int w, int h,
                           String text, int scale, int argb,
                           Object ha, Object va) {
        if (dst == null || text == null || scale <= 0) return;
        Object g = SBAccess.use("g2d", dst);
        SBAccess.call("text.drawInRect", g, text, x, y, w, h, scale, argb, ha, va);
    }

    /** Returns the drawn height in pixels. */
    public int drawWrapped(Object dst, int x, int y, int maxWidth, String text, int scale, int argb) {
        if (dst == null || text == null || scale <= 0) return 0;
        Object g = SBAccess.use("g2d", dst);
        Integer drawn = SBAccess.use(Integer.class, "text.drawWrapped", g, text, x, y, maxWidth, scale, argb);
        return drawn == null ? 0 : drawn;
    }
}
