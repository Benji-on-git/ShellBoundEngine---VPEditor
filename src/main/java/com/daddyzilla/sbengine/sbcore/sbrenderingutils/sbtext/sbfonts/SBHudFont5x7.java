package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbfonts;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbglyphlibrary.SBGlyphLib;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbglyphlibrary.SBGlyphSet;

/**
 * HUD renderer for the built-in 5×7 glyph set.
 * Color/size/spacing are configurable; glyph data lives in SBGlyphLib.
 */
public class SBHudFont5x7 {

    private final int pixelSize;        // pixel scale for each dot
    private final int spacing;          // extra pixels between glyphs
    private int fontColor = 0xFFFFFFFF; // ARGB, default white

    // Shared glyph set (5×7)
    private static final SBGlyphSet GLYPHS = SBGlyphLib.HUD_5x7;

    public SBHudFont5x7(int pixelSize, int spacing) {
        this.pixelSize = Math.max(1, pixelSize);
        this.spacing   = Math.max(0, spacing);
    }

    /** Sets the default color for this font (ARGB). */
    public SBHudFont5x7 setColor(int argb) { this.fontColor = argb; return this; }

    /** Gets the default color for this font. */
    public int getColor() { return fontColor; }

    /** Draws text using the font's current default color. */
    public void drawText(SBGraphics2D g, String text, int x, int y) {
        drawText(g, text, x, y, fontColor);
    }

    /** Draws text with an explicit color (does not change the default). */
    public void drawText(SBGraphics2D g, String text, int x, int y, int argbColor) {
        if (text == null || text.isEmpty()) return;
        g.setColor(argbColor);

        final int w = GLYPHS.width();
        final int h = GLYPHS.height();
        final int advance = (w + spacing) * pixelSize;

        int cursorX = x;
        for (int i = 0; i < text.length(); i++) {
            int[] rows = GLYPHS.glyphRows(text.charAt(i));
            // draw 5×7 bits
            for (int row = 0; row < h; row++) {
                int bits = rows[row];
                for (int col = 0; col < w; col++) {
                    if (((bits >> (w - 1 - col)) & 1) != 0) {
                        g.fillRect(cursorX + col * pixelSize,
                                   y       + row * pixelSize,
                                   pixelSize, pixelSize);
                    }
                }
            }
            cursorX += advance;
        }
    }

    /** Returns [width, height] in pixels for this font and given text. */
    public int[] measure(String text) {
        if (text == null) return new int[]{0, 0};
        int w = text.length() * (GLYPHS.width() + spacing) * pixelSize;
        int h = GLYPHS.height() * pixelSize;
        return new int[]{w, h};
    }
}
