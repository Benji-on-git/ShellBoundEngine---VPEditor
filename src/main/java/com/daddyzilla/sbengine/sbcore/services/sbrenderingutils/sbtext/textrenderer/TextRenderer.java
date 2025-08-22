/**
 * SBEngine Text System — TextRenderer
 *
 * Role:
 *   - AWT/Swing-free bitmap font renderer used by the text subsystem.
 *   - Provides core routines for drawing text into SBGraphics2D using
 *     a BitmapSet (glyph atlas) such as HUD_5x7.
 *   - Offers alignment helpers, greedy word wrapping, and block layout
 *     to integrate text cleanly into UI panels and in-world overlays.
 *
 * Features:
 *   - Configurable pixel size, glyph spacing, line spacing, and tab width.
 *   - Alignment helpers: draw aligned at anchor point or inside a rect.
 *   - Greedy word wrapping: fits text into a given width with optional
 *     hard breaks and tab expansion.
 *   - Measurement utilities: returns pixel width/height for single lines
 *     or wrapped blocks (useful for UI layout).
 *   - Rendering flags:
 *       • Bit polarity (normal/inverted)
 *       • Bit order (MSB/LSB first)
 *       • Vertical flip (top-down vs bottom-up rows)
 *   - Fallback glyph support for missing characters.
 *
 * Usage:
 *   // Simple draw
 *   TextRenderer.drawText(g, "Hello", 10, 20);
 *
 *   // With alignment
 *   TextRenderer.drawTextAligned(g, "Centered", 100, 50,
 *       2, 0xFF00FF00,
 *       TextRenderer.HAlign.CENTER,
 *       TextRenderer.VAlign.MIDDLE);
 *
 *   // Wrapped into a 200px box
 *   TextRenderer.drawWrappedInRect(g, paragraph, 0, 0, 200, 100,
 *       1, 0xFFFFFFFF,
 *       TextRenderer.HAlign.LEFT,
 *       TextRenderer.VAlign.TOP);
 *
 * Placement:
 *   - Lives in `sbtext.textrenderer` as the lowest-level rasterizer.
 *   - Consumed by higher-level facades (TextManager, panels, overlays).
 *
 * Dependencies:
 *   - SBGraphics2D (render target)
 *   - BitmapSet / BitmapFont (glyph sources)
 */


package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textrenderer;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fonts.BitmapFont;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontsetlist.BitmapSet;

/**
 * Bitmap text renderer (AWT-free) with:
 * - Configurable bit order (MSB/LSB), row order (top/bottom), and polarity
 * - Fallback glyph for missing characters
 * - Newlines/tabs, alignment helpers, greedy word wrapping
 */
public final class TextRenderer {
    private TextRenderer() {}

    public enum HAlign { LEFT, CENTER, RIGHT }
    public enum VAlign { TOP, MIDDLE, BOTTOM }

    // ========= Configuration =========
    private static BitmapSet bitmap      = BitmapFont.HUD_5x7;
    private static int        PIXEL_SIZE   = 2;
    private static int        SPACING      = 1;              // glyph spacing (in bitmap pixels)
    private static int        DEFAULT_COLOR= 0xFFFFFFFF;
    private static int        TAB_SPACES   = 4;              // measured in glyph cells
    private static int        LINE_SPACING_PX = 0;           // extra px between lines (after scaling)

    // Rendering behavior
    private static volatile int     BIT_POLARITY  = 0;       // 0: bit==1 draws, 1: inverted
    private static volatile boolean MSB_FIRST     = true;    // true => MSB maps to leftmost pixel
    private static volatile boolean VERTICAL_FLIP = false;   // true => rows[] stored bottom->top
    private static volatile char    MISSING_GLYPH = '?';

    public static void setBitmapSet(BitmapSet set)           { if (set != null) bitmap = set; }
    public static void setPixelSize(int px)                    { PIXEL_SIZE = Math.max(1, px); }
    public static void setSpacing(int sp)                      { SPACING = Math.max(0, sp); }
    public static void setDefaultColor(int argb)               { DEFAULT_COLOR = argb; }
    public static void setTabSpaces(int spaces)                { TAB_SPACES = Math.max(1, spaces); }
    public static void setLineSpacingPixels(int extraPx)       { LINE_SPACING_PX = Math.max(0, extraPx); }
    public static void forceBitPolarity(int mode)              { BIT_POLARITY = (mode & 1); }
    public static void forceMsbFirst(boolean msbFirst)         { MSB_FIRST = msbFirst; }
    public static void forceVerticalFlip(boolean flip)         { VERTICAL_FLIP = flip; }
    public static void setMissingGlyph(char fallback)          { MISSING_GLYPH = fallback; }

    // ========= Core Rendering =========
    public static void drawText(SBGraphics2D g, String text, int x, int y) {
        drawText(g, text, x, y, 1, DEFAULT_COLOR);
    }

    public static void drawText(SBGraphics2D g, String text, int x, int y, int scale, int argbColor) {
        if (g == null || text == null || text.isEmpty() || scale <= 0) return;

        final int px  = PIXEL_SIZE * scale;
        final int gw  = bitmap.width();
        final int gh  = bitmap.height();
        final int cellAdvance = (gw + SPACING) * px;
        final int lineAdvance = gh * px + LINE_SPACING_PX;

        g.setColor(argbColor);

        final int baseX = x;
        int cx = x, cy = y;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            // controls
            if (ch == '\n') { cx = baseX; cy += lineAdvance; continue; }
            if (ch == '\t') {
                int tabWidth = TAB_SPACES * cellAdvance;
                int offsetInLine = cx - baseX;
                cx = baseX + ((offsetInLine + tabWidth) / tabWidth) * tabWidth;
                continue;
            }

            // glyph rows with fallback
            int[] rows = bitmap.BitmapRows(ch);
            if (rows == null && ch != MISSING_GLYPH) rows = bitmap.BitmapRows(MISSING_GLYPH);
            if (rows == null) { cx += cellAdvance; continue; }

            // draw glyph
            for (int row = 0; row < gh; row++) {
                final int srcRow = VERTICAL_FLIP ? (gh - 1 - row) : row;
                int bits = rows[srcRow];

                for (int col = 0; col < gw; col++) {
                    final int bitPos = MSB_FIRST ? (gw - 1 - col) : col;
                    boolean on = ((bits >>> bitPos) & 1) == 1;
                    if (BIT_POLARITY == 1) on = !on;
                    if (on) g.fillRect(cx + col * px, cy + row * px, px, px);
                }
            }

            cx += cellAdvance;
        }
    }

    // ========= Measurement =========
    public static int[] measure(String text, int scale) {
        if (text == null || text.isEmpty() || scale <= 0) return new int[]{0, 0};

        final int px  = PIXEL_SIZE * scale;
        final int gw  = bitmap.width();
        final int gh  = bitmap.height();
        final int cellAdvance = (gw + SPACING) * px;

        int maxW = 0, curW = 0, lines = 1;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '\n') {
                if (curW >= cellAdvance && SPACING > 0) curW -= SPACING * px; // trim trailing space
                maxW = Math.max(maxW, curW);
                curW = 0;
                lines++;
                continue;
            }
            if (ch == '\t') {
                int tabWidth = TAB_SPACES * cellAdvance;
                curW = ((curW + tabWidth) / tabWidth) * tabWidth;
                continue;
            }

            curW += cellAdvance;
        }

        if (curW >= cellAdvance && SPACING > 0) curW -= SPACING * px;
        maxW = Math.max(maxW, curW);

        int totalH = lines * gh * px + (lines - 1) * LINE_SPACING_PX;
        return new int[]{maxW, totalH};
    }

    public static int[] measure(String text) { return measure(text, 1); }

    // ========= Alignment / Rect helpers =========
    public static void drawTextAligned(SBGraphics2D g, String text, int ax, int ay,
                                       int scale, int argbColor, HAlign hAlign, VAlign vAlign) {
        int[] m = measure(text, scale);
        int tx = switch (hAlign) {
            case LEFT   -> ax;
            case CENTER -> ax - (m[0] / 2);
            case RIGHT  -> ax - m[0];
        };
        int ty = switch (vAlign) {
            case TOP    -> ay;
            case MIDDLE -> ay - (m[1] / 2);
            case BOTTOM -> ay - m[1];
        };
        drawText(g, text, tx, ty, scale, argbColor);
    }

    public static void drawTextAligned(SBGraphics2D g, String text, int ax, int ay,
                                       HAlign hAlign, VAlign vAlign) {
        drawTextAligned(g, text, ax, ay, 1, DEFAULT_COLOR, hAlign, vAlign);
    }

    public static void drawTextInRect(SBGraphics2D g, String text, int x, int y, int w, int h,
                                      int scale, int argbColor, HAlign hAlign, VAlign vAlign) {
        int[] m = measure(text, scale);
        int tx = switch (hAlign) {
            case LEFT   -> x;
            case CENTER -> x + (w - m[0]) / 2;
            case RIGHT  -> x + w - m[0];
        };
        int ty = switch (vAlign) {
            case TOP    -> y;
            case MIDDLE -> y + (h - m[1]) / 2;
            case BOTTOM -> y + h - m[1];
        };
        drawText(g, text, tx, ty, scale, argbColor);
    }

    public static void drawTextInRect(SBGraphics2D g, String text, int x, int y, int w, int h,
                                      HAlign hAlign, VAlign vAlign) {
        drawTextInRect(g, text, x, y, w, h, 1, DEFAULT_COLOR, hAlign, vAlign);
    }

    // ========= Word wrap =========
    /** Greedy word wrap to lines that fit maxWidth (px). Handles '\n' and tabs. */
    public static List<String> wrapToLines(String text, int maxWidth, int scale) {
        ArrayList<String> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        if (maxWidth <= 0 || scale <= 0) { out.add(text); return out; }

        final int px  = PIXEL_SIZE * scale;
        final int gw  = bitmap.width();
        final int cellAdvance = (gw + SPACING) * px;

        // Normalize tabs to spaces so wrapping is deterministic
        String tabSpaces = " ".repeat(TAB_SPACES);
        String normalized = text.replace("\t", tabSpaces);

        // Split paragraphs but keep empties
        String[] paragraphs = normalized.split("\\n", -1);

        for (String para : paragraphs) {
            if (para.isEmpty()) { out.add(""); continue; }

            String[] words = para.trim().split("\\s+");
            StringBuilder line = new StringBuilder();
            int lineWidth = 0;

            for (String w : words) {
                int wWidth = w.length() * cellAdvance;

                if (line.length() == 0) {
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
                        line.setLength(0);
                        lineWidth = 0;
                    }
                } else {
                    int candidate = lineWidth + cellAdvance /* space */ + wWidth;
                    if (candidate <= maxWidth) {
                        line.append(' ').append(w);
                        lineWidth = candidate;
                    } else {
                        out.add(line.toString());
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
        }

        return out;
    }

    /** Measure wrapped block (width = longest line, height = sum of line heights). */
    public static int[] measureWrapped(String text, int maxWidth, int scale) {
        List<String> lines = wrapToLines(text, maxWidth, scale);
        if (lines.isEmpty()) return new int[]{0, 0};

        int maxW = 0;
        for (String line : lines) {
            int[] m = measure(line, scale);
            if (m[0] > maxW) maxW = m[0];
        }

        final int px  = PIXEL_SIZE * scale;
        final int gh  = bitmap.height();
        int totalH = lines.size() * gh * px + (lines.size() - 1) * LINE_SPACING_PX;

        return new int[]{maxW, totalH};
    }

    /** Draw wrapped text starting at (x,y). Returns total height drawn in pixels. */
    public static int drawWrapped(SBGraphics2D g, String text, int x, int y,
                                  int maxWidth, int scale, int argbColor) {
        List<String> lines = wrapToLines(text, maxWidth, scale);
        if (lines.isEmpty()) return 0;

        final int px  = PIXEL_SIZE * scale;
        final int gh  = bitmap.height();
        final int lineAdvance = gh * px + LINE_SPACING_PX;

        g.setColor(argbColor);

        int cy = y;
        for (String line : lines) {
            drawText(g, line, x, cy, scale, argbColor);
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
        List<String> lines = wrapToLines(text, w, scale);

        final int px  = PIXEL_SIZE * scale;
        final int gh  = bitmap.height();
        final int lineAdvance = gh * px + LINE_SPACING_PX;

        // total block height for vertical alignment
        int totalH = lines.isEmpty() ? 0 : lines.size() * gh * px + (lines.size() - 1) * LINE_SPACING_PX;

        int startY = switch (vAlign) {
            case TOP    -> y;
            case MIDDLE -> y + (h - totalH) / 2;
            case BOTTOM -> y + h - totalH;
        };

        int cy = startY;
        for (String line : lines) {
            int[] m = measure(line, scale);
            int tx = switch (hAlign) {
                case LEFT   -> x;
                case CENTER -> x + (w - m[0]) / 2;
                case RIGHT  -> x + w - m[0];
            };
            drawText(g, line, tx, cy, scale, argbColor);
            cy += lineAdvance;
        }
    }
}
