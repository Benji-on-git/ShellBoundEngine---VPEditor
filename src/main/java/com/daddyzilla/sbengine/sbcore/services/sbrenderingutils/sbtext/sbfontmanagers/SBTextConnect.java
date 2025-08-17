package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontmanagers;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontutils.SBTextMetrics;

/**
 * Facade used by viewport/UI to layout and draw text with either a bitmap or vector font.
 * - Metrics are returned in pixels for the configured size.
 * - Drawing: bitmap draws directly; vector currently falls back to the fallback face until the vector renderer is wired.
 */
public final class SBTextConnect {

    // --- enums kept local to avoid extra dependencies ---
    public enum Hinting { NONE, SNAP_X, SNAP_XY }
    public enum Align   { LEFT, CENTER, RIGHT }

    // --- configuration state ---
    private final SBFontManager fontManager; // may be null if not using a registry
    private SBFontWrapper face;              // current primary face (required before use)
    private SBFontWrapper fallback;          // optional fallback face (e.g., 5x7 bitmaps)

    private int sizePx = 16;
    private int colorARGB = 0xFFFFFFFF;
    private boolean kerningEnabled = true;
    private Hinting hinting = Hinting.NONE;

    // --- construction ---
    public SBTextConnect() { this.fontManager = null; }
    public SBTextConnect(SBFontManager manager) { this.fontManager = manager; }

    // --- configuration API ---

    /** Look up a face by key from SBFontManager. */
    public void setFaceKey(String key) {
        if (fontManager == null) {
            throw new IllegalStateException("No SBFontManager set; use setFace(...) or construct with a manager.");
        }
        SBFontWrapper f = fontManager.get(key);
        if (f == null) throw new IllegalArgumentException("Unknown face key: " + key);
        this.face = f;
    }

    /** Directly set the face wrapper (bitmap or vector). */
    public void setFace(SBFontWrapper face) {
        if (face == null) throw new IllegalArgumentException("face == null");
        this.face = face;
    }

    public void setSizePx(int px) { this.sizePx = Math.max(1, px); }
    public void setColorARGB(int argb) { this.colorARGB = argb; }
    public void setKerningEnabled(boolean on) { this.kerningEnabled = on; }
    public void setHintingMode(Hinting mode) { this.hinting = (mode == null) ? Hinting.NONE : mode; }
    public void setFallbackFace(SBFontWrapper fallback) { this.fallback = fallback; }

    // --- queries ---

    public SBTextMetrics measure(String text) {
        ensureFace();
        if (text == null || text.isEmpty()) {
            int ascent = baselineToTopPx();
            int descent = baselineToBottomPx();
            int lh = lineHeightPx();
            return new SBTextMetrics(0, ascent, descent, lh);
        }

        int ascent = baselineToTopPx();
        int descent = baselineToBottomPx();
        int lineHeight = lineHeightPx();

        int maxWidth = 0;
        int lineWidth = 0;
        Character prev = null;
        SBFontWrapper prevFaceUsed = face; // track for kerning within same face

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '\n') {
                maxWidth = Math.max(maxWidth, lineWidth);
                lineWidth = 0;
                prev = null;
                prevFaceUsed = face;
                continue;
            }

            SBFontWrapper use = chooseFaceForChar(ch);
            if (kerningEnabled && prev != null && use == prevFaceUsed && use.kind() == SBFontWrapper.Kind.VECTOR) {
                lineWidth += use.kerningPx(prev.charValue(), ch, sizePx);
                if (hinting != Hinting.NONE) lineWidth = snapX(lineWidth);
            }

            lineWidth += use.advancePx(ch, sizePx);
            if (hinting != Hinting.NONE) lineWidth = snapX(lineWidth);

            prev = Character.valueOf(ch);
            prevFaceUsed = use;
        }
        maxWidth = Math.max(maxWidth, lineWidth);

        return new SBTextMetrics(maxWidth, ascent, descent, lineHeight);
    }

    public int lineHeightPx() {
        ensureFace();
        if (face.kind() == SBFontWrapper.Kind.BITMAP) {
            return face.bitmapHeight() + 1;
        } else {
            int lh = face.lineHeightPx(sizePx);
            return (hinting == Hinting.SNAP_XY) ? snapY(lh) : lh;
        }
    }

    /** Ascent (pixels) = baseline to top. */
    public int baselineToTopPx() {
        ensureFace();
        int a = face.ascentPx(sizePx);
        return (hinting == Hinting.SNAP_XY) ? snapY(a) : a;
    }

    /** Descent (pixels) = baseline to bottom (positive magnitude). */
    public int baselineToBottomPx() {
        ensureFace();
        int d = face.descentPx(sizePx);
        return (hinting == Hinting.SNAP_XY) ? snapY(d) : d;
    }

    // --- drawing ---

    public void drawText(SBGraphics2D g, String text, int x, int y) {
        drawText(g, text, x, y, Integer.MAX_VALUE, Align.LEFT);
    }

    public void drawText(SBGraphics2D g, String text, int x, int y, int maxWidth, Align align) {
        ensureFace();
        if (text == null || text.isEmpty()) return;

        final int lineHeight = lineHeightPx();
        int cursorX = x;
        int baselineY = (face.kind() == SBFontWrapper.Kind.VECTOR && hinting == Hinting.SNAP_XY) ? snapY(y) : y;

        String[] lines = wrapByWords(text, maxWidth);
        g.setColor(colorARGB);

        for (String line : lines) {
            int lineWidth = measure(line).width();
            int drawX = switch (align == null ? Align.LEFT : align) {
                case LEFT   -> cursorX;
                case CENTER -> cursorX + (maxWidth == Integer.MAX_VALUE ? 0 : (maxWidth - lineWidth) / 2);
                case RIGHT  -> cursorX + (maxWidth == Integer.MAX_VALUE ? 0 : (maxWidth - lineWidth));
            };
            if (face.kind() == SBFontWrapper.Kind.VECTOR && hinting != Hinting.NONE) {
                drawX = snapX(drawX);
            }

            drawSingleLine(g, line, drawX, baselineY);

            baselineY += lineHeight;
            if (face.kind() == SBFontWrapper.Kind.VECTOR && hinting == Hinting.SNAP_XY) {
                baselineY = snapY(baselineY);
            }
        }
    }

    // --- accessors ---

    public SBFontWrapper currentFace() { return face; }
    public int sizePx() { return sizePx; }

    // --- internals -----------------------------------------------------------

    private void drawSingleLine(SBGraphics2D g, String line, int x, int baselineY) {
        int cx = x;
        Character prev = null;
        SBFontWrapper prevUsed = face;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            SBFontWrapper use = chooseFaceForChar(ch);

            if (kerningEnabled && prev != null && use == prevUsed && use.kind() == SBFontWrapper.Kind.VECTOR) {
                cx += use.kerningPx(prev.charValue(), ch, sizePx);
                if (hinting != Hinting.NONE) cx = snapX(cx);
            }

            // draw by kind
            if (use.kind() == SBFontWrapper.Kind.BITMAP) {
                drawBitmapGlyph(g, use, ch, cx, baselineY);
            } else {
                // Vector branch:
                // Until a vector renderer is wired, prefer drawing with fallback if present.
                if (fallback != null && fallback.kind() == SBFontWrapper.Kind.BITMAP) {
                    drawBitmapGlyph(g, fallback, ch, cx, baselineY);
                } else {
                    // TODO: call your vector renderer here using use.glyphPath(ch) transformed by sizePx.
                }
            }

            cx += use.advancePx(ch, sizePx);
            if (use.kind() == SBFontWrapper.Kind.VECTOR && hinting != Hinting.NONE) {
                cx = snapX(cx);
            }

            prev = Character.valueOf(ch);
            prevUsed = use;
        }
    }

    private void drawBitmapGlyph(SBGraphics2D g, SBFontWrapper wrapper, char ch, int x, int baselineY) {
        // baselineY is baseline; bitmaps are top-aligned by ascent = height
        int topY = baselineY - wrapper.bitmapHeight();
        int[] rows = wrapper.bitmapRows(ch);
        int w = wrapper.bitmapWidth();
        int h = wrapper.bitmapHeight();

        for (int row = 0; row < h; row++) {
            int bits = rows[row];
            for (int col = 0; col < w; col++) {
                if (((bits >> (w - 1 - col)) & 1) != 0) {
                    g.fillRect(x + col, topY + row, 1, 1);
                }
            }
        }
    }

    private SBFontWrapper chooseFaceForChar(char ch) {
        // Bitmap faces always "have" a glyph (their sets return a visible missing pattern).
        if (face.kind() == SBFontWrapper.Kind.BITMAP) return face;

        // Vector: prefer primary if it has a path; otherwise fallback if supplied.
        if (face.glyphPath(ch) != null) return face;
        if (fallback != null) return fallback;
        return face; // will space correctly even if it can't draw the outline yet
    }

    private String[] wrapByWords(String text, int maxWidth) {
        if (maxWidth == Integer.MAX_VALUE) return text.split("\n", -1);
        String[] paragraphs = text.split("\n", -1);
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();

        for (String para : paragraphs) {
            if (para.isEmpty()) {
                lines.add("");
                continue;
            }
            String[] words = para.split(" ");
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < words.length; i++) {
                String candidate = (line.length() == 0) ? words[i] : (line + " " + words[i]);
                int w = measure(candidate).width();
                if (w <= maxWidth || line.length() == 0) {
                    line.setLength(0);
                    line.append(candidate);
                } else {
                    lines.add(line.toString());
                    line.setLength(0);
                    line.append(words[i]);
                }
            }
            lines.add(line.toString());
        }

        return lines.toArray(new String[0]);
    }

    private void ensureFace() {
        if (face == null) {
            throw new IllegalStateException("No face set. Call setFaceKey(...) or setFace(...) first.");
        }
    }

    // --- hinting helpers (used so the field doesn't sit idle) ---
    private int snapX(int x) {
        return (hinting == Hinting.SNAP_X || hinting == Hinting.SNAP_XY) ? Math.round(x) : x;
    }

    private int snapY(int y) {
        return (hinting == Hinting.SNAP_XY) ? Math.round(y) : y;
    }
}
