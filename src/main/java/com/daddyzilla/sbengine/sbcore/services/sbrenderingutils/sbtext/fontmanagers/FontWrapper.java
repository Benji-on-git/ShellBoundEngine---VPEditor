/**
 * SBEngine Text System — FontWrapper
 *
 * Role:
 *   - Unifies two font paradigms:
 *       * BitmapSet  — fixed pixel cell fonts (HUD/debug).
 *       * VectorSet  — scalable outline fonts (FontPath-based).
 *   - Provides a single query surface for metrics, spacing, and outlines.
 *   - Used internally by FontManager and text layout/rendering (SBTextConnect).
 *
 * Features:
 *   - Kind enum distinguishes BITMAP vs VECTOR.
 *   - Factories: ofBitmap(set [, spacingPx]), ofVector(set).
 *   - Bitmap helpers: width(), height(), rows(char).
 *   - Vector helpers: glyphPath(char), advance(char), kerning(char,char).
 *   - Unified pixel metrics: advancePx(), kerningPx(), ascentPx(),
 *     descentPx(), lineHeightPx().
 *
 * Behavior:
 *   - Scaling: vector values are scaled from font-units → pixels
 *     using unitsPerEm() and requested sizePx.
 *   - Bitmap fonts always return fixed cell dimensions and spacing.
 *   - Throws IllegalStateException if using bitmap-only methods
 *     on a vector font (and vice versa).
 *
 * Placement:
 *   - Lives in `sbtext.fontmanagers` as the underlying adapter
 *     for both `FontManager` and higher-level renderers.
 *
 * Dependencies:
 *   - BitmapSet, VectorSet, FontPath
 *
 * Notes:
 *   - Immutable once constructed.
 *   - Lightweight wrapper; does not cache glyph rendering,
 *     only provides metrics and paths.
 */


package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontmanagers;

import java.util.Objects;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontsetlist.BitmapSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontsetlist.VectorSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontutils.FontPath;

/**
 * Wraps either a bitmap set or a vector set behind a unified API
 * so SBTextConnect can query metrics, advances, kerning, and outlines.
 */
public final class FontWrapper {

    public enum Kind { BITMAP, VECTOR }

    private final Kind kind;
    private final BitmapSet bitmap;   // when kind == BITMAP
    private final VectorSet vector;   // when kind == VECTOR

    // bitmap-only config
    private final int bitmapSpacingPx;  // extra spacing added to advance

    private FontWrapper(Kind kind, BitmapSet bitmap, VectorSet vector, int bitmapSpacingPx) {
        this.kind = kind;
        this.bitmap = bitmap;
        this.vector = vector;
        this.bitmapSpacingPx = bitmapSpacingPx;
    }

    /* ---------------- factories ---------------- */

    /** Bitmap face with default spacing = 1px. */
    public static FontWrapper ofBitmap(BitmapSet set) {
        return ofBitmap(set, 1);
    }

    /** Bitmap face with explicit spacing in pixels. */
    public static FontWrapper ofBitmap(BitmapSet set, int spacingPx) {
        Objects.requireNonNull(set, "set");
        return new FontWrapper(Kind.BITMAP, set, null, Math.max(0, spacingPx));
    }

    /** Vector face. */
    public static FontWrapper ofVector(VectorSet set) {
        Objects.requireNonNull(set, "set");
        return new FontWrapper(Kind.VECTOR, null, set, 0);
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
    public FontPath glyphPath(char ch) {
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
