package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontmanagers;

import java.util.Objects;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBBitmapSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBVectorSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontutils.SBFontPath;

/**
 * Wraps either a bitmap set or a vector set behind a unified API
 * so SBTextConnect can query metrics, advances, kerning, and outlines.
 */
public final class SBFontWrapper {

    public enum Kind { BITMAP, VECTOR }

    private final Kind kind;
    private final SBBitmapSet bitmap;   // when kind == BITMAP
    private final SBVectorSet vector;   // when kind == VECTOR

    // bitmap-only config
    private final int bitmapSpacingPx;  // extra spacing added to advance

    private SBFontWrapper(Kind kind, SBBitmapSet bitmap, SBVectorSet vector, int bitmapSpacingPx) {
        this.kind = kind;
        this.bitmap = bitmap;
        this.vector = vector;
        this.bitmapSpacingPx = bitmapSpacingPx;
    }

    /* ---------------- factories ---------------- */

    /** Bitmap face with default spacing = 1px. */
    public static SBFontWrapper ofBitmap(SBBitmapSet set) {
        return ofBitmap(set, 1);
    }

    /** Bitmap face with explicit spacing in pixels. */
    public static SBFontWrapper ofBitmap(SBBitmapSet set, int spacingPx) {
        Objects.requireNonNull(set, "set");
        return new SBFontWrapper(Kind.BITMAP, set, null, Math.max(0, spacingPx));
    }

    /** Vector face. */
    public static SBFontWrapper ofVector(SBVectorSet set) {
        Objects.requireNonNull(set, "set");
        return new SBFontWrapper(Kind.VECTOR, null, set, 0);
    }

    /* ---------------- identity ---------------- */

    public Kind kind() { return kind; }

    /* ---------------- bitmap-only helpers ---------------- */

    public int bitmapWidth() {
        ensureBitmap();
        return bitmap.width();
    }

    public int bitmapHeight() {
        ensureBitmap();
        return bitmap.height();
    }

    /** Raw bitmap row bitmasks (length == height). MSB = leftmost pixel. */
    public int[] bitmapRows(char ch) {
        ensureBitmap();
        int[] rows = bitmap.BitmapRows(ch);
        if (rows == null) rows = bitmap.BitmapRows('?');
        return rows;
    }

    /* ---------------- vector-only helpers ---------------- */

    /** Vector glyph outline in font units (null if missing). */
    public SBFontPath glyphPath(char ch) {
        ensureVector();
        return vector.glyphPath(ch);
    }

    /* ---------------- pixel-scaled metrics (common) ---------------- */

    /** Advance of a single character in pixels for the requested pixel size. */
    public int advancePx(char ch, int sizePx) {
        if (kind == Kind.BITMAP) {
            return bitmap.width() + bitmapSpacingPx;
        } else {
            return scaleRound(vector.advance(ch), sizePx);
        }
    }

    /** Kerning adjustment (px) for a pair, at the given pixel size. */
    public int kerningPx(char left, char right, int sizePx) {
        if (kind == Kind.BITMAP) return 0;
        int k = vector.kerning(left, right);
        return (k == 0) ? 0 : scaleRound(k, sizePx);
    }

    /** Baseline -> top in px. */
    public int ascentPx(int sizePx) {
        if (kind == Kind.BITMAP) {
            return bitmap.height(); // simple 5x7 style: baseline at cell bottom
        } else {
            return scaleRound(vector.ascent(), sizePx);
        }
    }

    /** Baseline -> bottom in px (positive magnitude). */
    public int descentPx(int sizePx) {
        if (kind == Kind.BITMAP) {
            return 0; // minimal bitmap has no separate descenders
        } else {
            return scaleRound(vector.descent(), sizePx);
        }
    }

    /** Line height (px). Bitmap uses +1px gap for readability. */
    public int lineHeightPx(int sizePx) {
        if (kind == Kind.BITMAP) {
            return bitmap.height() + 1;
        } else {
            return scaleRound(vector.lineHeight(), sizePx);
        }
    }

    /* ---------------- helpers ---------------- */

    private int scaleRound(int units, int sizePx) {
        float s = sizePx / (float) vector.unitsPerEm();
        return Math.round(units * s);
    }

    private void ensureBitmap() {
        if (kind != Kind.BITMAP) throw new IllegalStateException("Not a bitmap font");
    }

    private void ensureVector() {
        if (kind != Kind.VECTOR) throw new IllegalStateException("Not a vector font");
    }
}
