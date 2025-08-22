/**
 * SBEngine Text System — VectorSet
 *
 * Role:
 *   - Defines a vector (outline) font face in FONT UNITS, independent of pixels.
 *   - Exposes core line metrics (ascent, descent, lineGap, unitsPerEm) and
 *     per-glyph geometry/spacing needed to lay out and rasterize text.
 *   - Works with FontPath to describe glyph outlines (move/line/quad/cubic/close).
 *
 * Key Concepts:
 *   - Font units: all metrics and paths are in the font’s design space. Scale
 *     to pixels using scale = pxSize / unitsPerEm().
 *   - Layout essentials:
 *       • lineHeight() = ascent() + descent() + lineGap()
 *       • advance(ch)   = nominal horizontal advance in font units
 *       • kerning(a,b)  = optional pair adjustment (default 0)
 *   - Geometry:
 *       • glyphPath(ch) → FontPath (may return null; call hasGlyph(ch) first)
 *       • missingGlyph() provides a fallback character (default '?')
 *   - Hints:
 *       • hintToPixelGrid() indicates if the face prefers pixel snapping
 *       • monospaced() indicates fixed advance width
 *
 * Typical Usage:
 *   VectorSet font = ...; // implementation
 *   float s = font.scaleForPixelSize(16); // pixels per font-unit
 *   FontPath outline = font.glyphPath('A');
 *   int adv = font.advance('A');
 *   int kern = font.kerning('A', 'V');
 *   // rasterize outline * s into a pixel buffer, advance by (adv + kern) * s
 *
 * Placement:
 *   - Belongs in `sbtext.fontsetlist` alongside BitmapSet (bitmap face).
 *   - Consumed by vector text renderers/tessellators and layout code.
 *
 * Dependencies:
 *   - FontPath (vector outline command stream)
 *   - No AWT/Swing dependencies.
 */


package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontsetlist;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontutils.FontPath;

/**
 * Vector font "set" (face) API. All metrics are in FONT UNITS.
 * Renderers should scale by (pxSize / unitsPerEm()).
 */
public interface VectorSet {
    // ---- Line metrics (font units) ----
    int unitsPerEm();
    int ascent();      // positive magnitude above baseline
    int descent();     // positive magnitude below baseline
    int lineGap();     // extra leading

    default int lineHeight() {
        return ascent() + descent() + lineGap();
    }

    // ---- Geometry & spacing (font units) ----
    FontPath glyphPath(char ch);   // may return null if missing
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
