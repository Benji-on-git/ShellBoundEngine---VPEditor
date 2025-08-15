package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbglyphlibrary.SBGlyphLib;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbglyphlibrary.SBGlyphSet;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * Simple, engine-wide text drawing facade.
 * - Uses bitmap glyph sets (default: HUD 5x7) from SBGlyphLib.
 * - Renders via SBGraphics2D.fillRect() (AWT-free).
 * - Keeps a scale-compatible API with sensible defaults.
 *
 * Upgrades:
 * - Supports '\n' and '\t'.
 * - measure() handles multi-line and excludes trailing spacing per line.
 * - Alignment helpers: drawTextAligned() and drawTextInRect().
 * - NEW: Word-wrap helpers: measureWrapped(), drawWrapped(), drawWrappedInRect().
 */
public final class SBTextRenderer {
    private SBTextRenderer() {}

    public static enum HAlign { LEFT, CENTER, RIGHT }
    public static enum VAlign { TOP, MIDDLE, BOTTOM }

    private static SBGlyphSet GLYPHS = SBGlyphLib.HUD_5x7;
    private static int PIXEL_SIZE = 2;       // "font pixel" size multiplier
    private static int SPACING   = 1;        // horizontal spacing (glyph pixels) between characters
    private static int DEFAULT_COLOR = 0xFFFFFFFF;

    // Formatting controls
    private static int TAB_SPACES = 4;       // how many character cells a tab jump is
    private static int LINE_SPACING_PX = 0;  // extra vertical pixels between lines (after scaling)

    public static void setGlyphSet(SBGlyphSet set) { if (set != null) GLYPHS = set; }
    public static void setPixelSize(int px)        { if (px > 0) PIXEL_SIZE = px; }
    public static void setSpacing(int sp)          { if (sp >= 0) SPACING = sp; }
    public static void setDefaultColor(int argb)   { DEFAULT_COLOR = argb; }
    public static void setTabSpaces(int spaces)            { if (spaces >= 1) TAB_SPACES = spaces; }
    public static void setLineSpacingPixels(int extraPx)   { if (extraPx >= 0) LINE_SPACING_PX = extraPx; }

    // -------- Convenience (existing) --------
    public static void drawText(SBGraphics2D g, String text, int x, int y) {
        drawText(g, text, x, y, 1, DEFAULT_COLOR);
    }
    public static void drawTextScaled(SBGraphics2D g, String text, int x, int y, int scale) {
        drawText(g, text, x, y, scale, DEFAULT_COLOR);
    }
    public static void drawTextColored(SBGraphics2D g, String text, int x, int y, int argbColor) {
        drawText(g, text, x, y, 1, argbColor);
    }

    // -------- Core 2D renderer (tabs/newlines supported) --------
    public static void drawText(SBGraphics2D g, String text, int x, int y, int scale, int argbColor) {
        if (text == null || text.isEmpty() || scale <= 0) return;

        final int px = PIXEL_SIZE * scale;
        final int gw = GLYPHS.width();
        final int gh = GLYPHS.height();
        final int cellAdvance = (gw + SPACING) * px;
        final int lineAdvance = gh * px + LINE_SPACING_PX;

        g.setColor(argbColor);

        int baseX = x;
        int cursorX = x;
        int cursorY = y;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '\n') {
                cursorX = baseX;
                cursorY += lineAdvance;
                continue;
            }
            if (ch == '\t') {
                int tabWidth = TAB_SPACES * cellAdvance;
                int offsetInLine = cursorX - baseX;
                int nextStop = ((offsetInLine + tabWidth) / tabWidth) * tabWidth;
                cursorX = baseX + nextStop;
                continue;
            }

            int[] rows = GLYPHS.glyphRows(ch);
            if (rows == null) {
                cursorX += cellAdvance; // treat unknown as space advance
                continue;
            }

            for (int row = 0; row < gh; row++) {
                int bits = rows[row];
                for (int col = 0; col < gw; col++) {
                    if (((bits >> (gw - 1 - col)) & 1) != 0) {
                        g.fillRect(cursorX + col * px, cursorY + row * px, px, px);
                    }
                }
            }
            cursorX += cellAdvance;
        }
    }

    // -------- Measurement (multi-line, tabs) --------
    public static int[] measure(String text, int scale) {
        if (text == null || scale <= 0 || text.isEmpty()) return new int[]{0, 0};

        final int px = PIXEL_SIZE * scale;
        final int gw = GLYPHS.width();
        final int gh = GLYPHS.height();
        final int cellAdvance = (gw + SPACING) * px;

        int maxW = 0;
        int curW = 0;
        int lines = 1;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '\n') {
                if (curW >= cellAdvance && SPACING > 0) curW -= SPACING * px; // trim trailing space
                if (curW > maxW) maxW = curW;
                curW = 0;
                lines++;
                continue;
            }
            if (ch == '\t') {
                int tabWidth = TAB_SPACES * cellAdvance;
                int nextStop = ((curW + tabWidth) / tabWidth) * tabWidth;
                curW = nextStop;
                continue;
            }

            curW += cellAdvance;
        }

        if (curW >= cellAdvance && SPACING > 0) curW -= SPACING * px;
        if (curW > maxW) maxW = curW;

        int totalH = lines * gh * px + (lines - 1) * LINE_SPACING_PX;
        return new int[]{maxW, totalH};
    }
    public static int[] measure(String text) { return measure(text, 1); }

    // -------- Alignment helpers (existing) --------
    public static void drawTextAligned(SBGraphics2D g, String text, int ax, int ay, int scale, int argbColor,
                                       HAlign hAlign, VAlign vAlign) {
        int[] m = measure(text, scale);
        int tx = ax, ty = ay;

        switch (hAlign) {
            case LEFT:   tx = ax;               break;
            case CENTER: tx = ax - (m[0] / 2);  break;
            case RIGHT:  tx = ax - m[0];        break;
        }
        switch (vAlign) {
            case TOP:    ty = ay;               break;
            case MIDDLE: ty = ay - (m[1] / 2);  break;
            case BOTTOM: ty = ay - m[1];        break;
        }
        drawText(g, text, tx, ty, scale, argbColor);
    }
    public static void drawTextAligned(SBGraphics2D g, String text, int ax, int ay,
                                       HAlign hAlign, VAlign vAlign) {
        drawTextAligned(g, text, ax, ay, 1, DEFAULT_COLOR, hAlign, vAlign);
    }

    public static void drawTextInRect(SBGraphics2D g, String text, int x, int y, int w, int h,
                                      int scale, int argbColor, HAlign hAlign, VAlign vAlign) {
        int[] m = measure(text, scale);
        int tx, ty;

        switch (hAlign) {
            case LEFT:   tx = x;                  break;
            case CENTER: tx = x + (w - m[0]) / 2; break;
            case RIGHT:  tx = x + w - m[0];       break;
            default:     tx = x;                  break;
        }
        switch (vAlign) {
            case TOP:    ty = y;                  break;
            case MIDDLE: ty = y + (h - m[1]) / 2; break;
            case BOTTOM: ty = y + h - m[1];       break;
            default:     ty = y;                  break;
        }
        drawText(g, text, tx, ty, scale, argbColor);
    }
    public static void drawTextInRect(SBGraphics2D g, String text, int x, int y, int w, int h,
                                      HAlign hAlign, VAlign vAlign) {
        drawTextInRect(g, text, x, y, w, h, 1, DEFAULT_COLOR, hAlign, vAlign);
    }

    // ============================================================
    // NEW: Word wrap (2D)
    // ============================================================

    /** Greedy word wrap to lines that fit maxWidth. Handles '\n' and tabs. */
    public static java.util.List<String> wrapToLines(String text, int maxWidth, int scale) {
        java.util.ArrayList<String> out = new java.util.ArrayList<String>();
        if (text == null || text.isEmpty() || maxWidth <= 0 || scale <= 0) {
            if (text != null && !text.isEmpty()) out.add(text); // fallback: no wrap
            return out;
        }

        final int px = PIXEL_SIZE * scale;
        final int gw = GLYPHS.width();
        
        @SuppressWarnings("unused")
        final int gh = GLYPHS.height(); // (unused here but kept for clarity)
        final int cellAdvance = (gw + SPACING) * px;
        final int spaceAdvance = cellAdvance;

        // Replace tabs with spaces to keep wrap predictable
        String tabSpaces = repeat(' ', TAB_SPACES);
        String[] paragraphs = text.replace("\t", tabSpaces).split("\\n", -1);

        for (int p = 0; p < paragraphs.length; p++) {
            String para = paragraphs[p];

            // Preserve empty paragraphs (blank lines)
            if (para.length() == 0) {
                out.add("");
                continue;
            }

            String[] words = para.trim().split("\\s+");
            StringBuilder line = new StringBuilder();
            int lineWidth = 0;

            for (int wi = 0; wi < words.length; wi++) {
                String w = words[wi];
                int wWidth = w.length() * cellAdvance;

                if (line.length() == 0) {
                    // line is empty: place the word, or hard-break if too long
                    if (wWidth <= maxWidth) {
                        line.append(w);
                        lineWidth = wWidth;
                    } else {
                        // hard-break very long word into chunks
                        int charsPerLine = Math.max(1, maxWidth / cellAdvance);
                        int idx = 0;
                        while (idx < w.length()) {
                            int end = Math.min(w.length(), idx + charsPerLine);
                            out.add(w.substring(idx, end));
                            idx = end;
                        }
                        line.setLength(0);
                        lineWidth = 0;
                    }
                } else {
                    int candidate = lineWidth + spaceAdvance + wWidth;
                    if (candidate <= maxWidth) {
                        line.append(' ').append(w);
                        lineWidth = candidate;
                    } else {
                        // push current line
                        out.add(line.toString());
                        // start new line with word (or hard-break)
                        line.setLength(0);
                        if (wWidth <= maxWidth) {
                            line.append(w);
                            lineWidth = wWidth;
                        } else {
                            int charsPerLine = Math.max(1, maxWidth / cellAdvance);
                            int idx = 0;
                            while (idx < w.length()) {
                                int end = Math.min(w.length(), idx + charsPerLine);
                                out.add(w.substring(idx, end));
                                idx = end;
                            }
                            lineWidth = 0;
                        }
                    }
                }
            }

            if (line.length() > 0) out.add(line.toString());

            // If there was an explicit newline, ensure a blank line between paragraphs
            if (p < paragraphs.length - 1 && (paragraphs[p + 1].length() == 0)) {
                // already added as empty line above; no-op here
            }
        }

        return out;
    }

    /** Measure wrapped block (width = longest line, height = sum of line heights). */
    public static int[] measureWrapped(String text, int maxWidth, int scale) {
        java.util.List<String> lines = wrapToLines(text, maxWidth, scale);
        if (lines.isEmpty()) return new int[]{0, 0};

        int maxW = 0;
        int totalH;

        for (int i = 0; i < lines.size(); i++) {
            int[] m = measure(lines.get(i), scale);
            if (m[0] > maxW) maxW = m[0];
        }

        final int px = PIXEL_SIZE * scale;
        final int gh = GLYPHS.height();
        totalH = lines.size() * gh * px + (lines.size() - 1) * LINE_SPACING_PX;

        return new int[]{maxW, totalH};
    }

    /** Draw wrapped text starting at (x,y). Returns total height drawn in pixels. */
    public static int drawWrapped(SBGraphics2D g, String text, int x, int y, int maxWidth, int scale, int argbColor) {
        java.util.List<String> lines = wrapToLines(text, maxWidth, scale);
        if (lines.isEmpty()) return 0;

        final int px = PIXEL_SIZE * scale;
        final int gh = GLYPHS.height();
        final int lineAdvance = gh * px + LINE_SPACING_PX;

        int cy = y;
        for (int i = 0; i < lines.size(); i++) {
            drawText(g, lines.get(i), x, cy, scale, argbColor);
            cy += lineAdvance;
        }
        return cy - y - LINE_SPACING_PX; // total height (trim last extra spacing)
    }

    public static int drawWrapped(SBGraphics2D g, String text, int x, int y, int maxWidth) {
        return drawWrapped(g, text, x, y, maxWidth, 1, DEFAULT_COLOR);
    }

    /** Wrap and draw inside a rectangle with alignment. */
    public static void drawWrappedInRect(SBGraphics2D g, String text, int x, int y, int w, int h,
                                         int scale, int argbColor, HAlign hAlign, VAlign vAlign) {
        java.util.List<String> lines = wrapToLines(text, w, scale);
        final int px = PIXEL_SIZE * scale;
        final int gh = GLYPHS.height();
        final int lineAdvance = gh * px + LINE_SPACING_PX;

        // total block height for vertical alignment
        int totalH = lines.isEmpty() ? 0 : lines.size() * gh * px + (lines.size() - 1) * LINE_SPACING_PX;

        int startY;
        switch (vAlign) {
            case TOP:    startY = y;                    break;
            case MIDDLE: startY = y + (h - totalH) / 2; break;
            case BOTTOM: startY = y + h - totalH;       break;
            default:     startY = y;                    break;
        }

        int cy = startY;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int[] m = measure(line, scale);
            int tx;
            switch (hAlign) {
                case LEFT:   tx = x;                 break;
                case CENTER: tx = x + (w - m[0]) / 2; break;
                case RIGHT:  tx = x + w - m[0];      break;
                default:     tx = x;                 break;
            }
            drawText(g, line, tx, cy, scale, argbColor);
            cy += lineAdvance;
        }
    }

    public static void drawWrappedInRect(SBGraphics2D g, String text, int x, int y, int w, int h,
                                         HAlign hAlign, VAlign vAlign) {
        drawWrappedInRect(g, text, x, y, w, h, 1, DEFAULT_COLOR, hAlign, vAlign);
    }

    // -------- small util --------
    private static String repeat(char c, int count) {
        if (count <= 0) return "";
        char[] arr = new char[count];
        for (int i = 0; i < count; i++) arr[i] = c;
        return new String(arr);
    }
}
