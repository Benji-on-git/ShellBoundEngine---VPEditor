/**
 * SBEngine Text System — BitmapSet
 *
 * Role:
 *   - Defines a bitmap font glyph set where each character is represented
 *     as a fixed pixel matrix (rows of bits).
 *   - Provides glyph width, height, and raw bitmap rows for rendering text
 *     without relying on vector outlines or external font engines.
 *
 * Key Concepts:
 *   - Grid-based: each glyph is described as a series of int rows, where each bit
 *     corresponds to an on/off pixel (MSB = leftmost pixel).
 *   - Fixed height: all glyphs share the same vertical size (height()), but may
 *     vary horizontally depending on implementation.
 *   - Advance width: convenience method `advance(spacing)` returns how far the
 *     cursor should move after rendering a glyph, allowing custom spacing/kerning.
 *
 * Typical Usage:
 *   BitmapSet font = new Hud5x7Font();  // implementation of BitmapSet
 *   int[] rows = font.BitmapRows('A');  // get bitmap rows for 'A'
 *   int w = font.width();
 *   int h = font.height();
 *   // renderer iterates bits in rows[] to draw pixels
 *
 * Placement:
 *   - Belongs in `sbtext.fontsetlist`, as it represents a font definition
 *     rather than runtime layout or metrics.
 *
 * Dependencies:
 *   - None. Implementations provide actual glyph tables.
 *
 * Consumers:
 *   - SBTextRenderer: rasterizes text from bitmap glyphs into SBRawImage.
 *   - HUD / debug text systems where performance and simplicity matter more
 *     than vector scaling.
 */


package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontsetlist;

public interface BitmapSet {
    int width();
    int height();
    int[] BitmapRows(char ch);           // length == height(); MSB = leftmost pixel
    default int advance(int spacing) { return width() + spacing; }
}
