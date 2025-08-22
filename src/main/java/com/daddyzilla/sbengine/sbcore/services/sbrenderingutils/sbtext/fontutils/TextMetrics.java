/**
 * SBEngine Text System — TextMetrics
 *
 * Role:
 *   - Immutable container for the pixel measurements of a laid-out string or line.
 *   - Captures both horizontal (width) and vertical (ascent, descent, lineHeight)
 *     dimensions in absolute pixels.
 *   - Used by layout engines, renderers, and UI panels to size text blocks
 *     without depending on heavyweight font libraries.
 *
 * Key Concepts:
 *   - Immutable: values are clamped to >=0 and cannot change after construction.
 *   - Dual naming: provides both classic typographic terms (ascent, descent)
 *     and mirrored *Px fields for consistency with SBEngine conventions.
 *   - Derived values: `contentHeight()` gives ascent+descent (excludes extra leading).
 *
 * Typical Usage:
 *   TextMetrics m = new TextMetrics(width, ascent, descent, lineHeight);
 *   int totalHeight = m.lineHeight();
 *   int textBlockHeight = m.contentHeight();
 *   int textWidth = m.width();
 *
 * Placement:
 *   - Belongs in `sbtext.fontutils`, alongside `FontPath` and other
 *     low-level font/layout primitives.
 *
 * Dependencies:
 *   - None. Pure value object.
 *
 * Consumers:
 *   - SBTextRenderer for block sizing.
 *   - Layout managers (HUD, editor panels, toolbars).
 *   - Potentially persisted for cached text measurements.
 */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontutils;

/** Immutable pixel metrics for a laid-out string/line. */
public final class TextMetrics {
    // Classic names
    public final int width;       // total width in px
    public final int ascent;      // baseline -> top in px
    public final int descent;     // baseline -> bottom in px (positive)
    public final int lineHeight;  // px

    // Mirrored names (if other parts of the code prefer *Px)
    public final int widthPx;
    public final int ascentPx;
    public final int descentPx;
    public final int lineHeightPx;

    /** Primary ctor used by SBTextConnect. */
    public TextMetrics(int width, int ascent, int descent, int lineHeight) {
        this.width      = Math.max(0, width);
        this.ascent     = Math.max(0, ascent);
        this.descent    = Math.max(0, descent);
        this.lineHeight = Math.max(0, lineHeight);

        // mirror
        this.widthPx      = this.width;
        this.ascentPx     = this.ascent;
        this.descentPx    = this.descent;
        this.lineHeightPx = this.lineHeight;
    }

    /** Optional convenience: if some callers only had width/height. */
    public TextMetrics(int width, int height) {
        this(width, height, 0, height);
    }

    // Getters (so both field and method styles work)
    public int width()      { return width; }
    public int ascent()     { return ascent; }
    public int descent()    { return descent; }
    public int lineHeight() { return lineHeight; }

    /** Height excluding extra leading. */
    public int contentHeight() { return ascent + descent; }

    @Override public String toString() {
        return "SBTextMetrics{width=" + width +
               ", ascent=" + ascent +
               ", descent=" + descent +
               ", lineHeight=" + lineHeight + "}";
    }
}
