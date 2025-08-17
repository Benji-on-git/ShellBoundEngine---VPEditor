package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontutils;

/** Immutable pixel metrics for a laid-out string/line. */
public final class SBTextMetrics {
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
    public SBTextMetrics(int width, int ascent, int descent, int lineHeight) {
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
    public SBTextMetrics(int width, int height) {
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
