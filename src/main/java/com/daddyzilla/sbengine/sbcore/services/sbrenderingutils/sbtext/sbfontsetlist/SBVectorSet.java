package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontutils.SBFontPath;

/**
 * Vector font "set" (face) API. All metrics are in FONT UNITS.
 * Renderers should scale by (pxSize / unitsPerEm()).
 */
public interface SBVectorSet {
    // ---- Line metrics (font units) ----
    int unitsPerEm();
    int ascent();      // positive magnitude above baseline
    int descent();     // positive magnitude below baseline
    int lineGap();     // extra leading

    default int lineHeight() {
        return ascent() + descent() + lineGap();
    }

    // ---- Geometry & spacing (font units) ----
    SBFontPath glyphPath(char ch);   // may return null if missing
    int advance(char ch);
    default int kerning(char left, char right) { return 0; }

    // ---- Hints/capabilities ----
    default boolean hasGlyph(char ch) { return glyphPath(ch) != null; }
    default char missingGlyph() { return '?'; }
    default boolean hintToPixelGrid() { return false; }
    default boolean monospaced() { return false; }

    // ---- Helper ----
    default float scaleForPixelSize(int pxSize) {
        return pxSize / (float) unitsPerEm();
    }
}
