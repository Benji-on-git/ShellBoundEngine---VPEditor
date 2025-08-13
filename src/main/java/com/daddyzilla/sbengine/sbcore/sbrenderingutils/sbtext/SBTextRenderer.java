package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbfonts.sbglyphlibrary.SBGlyphLib;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbfonts.sbglyphlibrary.SBGlyphSet;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * Simple, engine-wide text drawing facade.
 * - Uses bitmap glyph sets (default: HUD 5x7) from SBGlyphLib.
 * - Renders via SBGraphics2D.fillRect() (AWT-free).
 * - Keeps a scale-compatible API with sensible defaults.
 */
public final class SBTextRenderer {
    private SBTextRenderer() {}

    private static SBGlyphSet GLYPHS = SBGlyphLib.HUD_5x7;
    private static int PIXEL_SIZE = 2;
    private static int SPACING = 1;
    private static int DEFAULT_COLOR = 0xFFFFFFFF;

    public static void setGlyphSet(SBGlyphSet set) { if (set != null) GLYPHS = set; }
    public static void setPixelSize(int px)        { if (px > 0) PIXEL_SIZE = px; }
    public static void setSpacing(int sp)          { if (sp >= 0) SPACING = sp; }
    public static void setDefaultColor(int argb)   { DEFAULT_COLOR = argb; }

    // Minimal convenience (uses defaults: scale=1, default color)
    public static void drawText(SBGraphics2D g, String text, int x, int y) {
        drawText(g, text, x, y, 1, DEFAULT_COLOR);
    }

    // Distinctly named helpers (avoid signature clash)
    public static void drawTextScaled(SBGraphics2D g, String text, int x, int y, int scale) {
        drawText(g, text, x, y, scale, DEFAULT_COLOR);
    }

    public static void drawTextColored(SBGraphics2D g, String text, int x, int y, int argbColor) {
        drawText(g, text, x, y, 1, argbColor);
    }

    // Core renderer
    public static void drawText(SBGraphics2D g, String text, int x, int y, int scale, int argbColor) {
        if (text == null || text.isEmpty() || scale <= 0) return;

        final int px = PIXEL_SIZE * scale;
        final int w = GLYPHS.width();
        final int h = GLYPHS.height();
        final int advance = (w + SPACING) * px;

        g.setColor(argbColor);

        int cursorX = x;
        for (int i = 0; i < text.length(); i++) {
            int[] rows = GLYPHS.glyphRows(text.charAt(i));
            for (int row = 0; row < h; row++) {
                int bits = rows[row];
                for (int col = 0; col < w; col++) {
                    if (((bits >> (w - 1 - col)) & 1) != 0) {
                        g.fillRect(cursorX + col * px, y + row * px, px, px);
                    }
                }
            }
            cursorX += advance;
        }
    }

    public static int[] measure(String text, int scale) {
        if (text == null || scale <= 0) return new int[]{0, 0};
        final int px = PIXEL_SIZE * scale;
        int w = text.length() * (GLYPHS.width() + SPACING) * px;
        int h = GLYPHS.height() * px;
        return new int[]{w, h};
    }

    public static int[] measure(String text) {
        return measure(text, 1);
    }
}