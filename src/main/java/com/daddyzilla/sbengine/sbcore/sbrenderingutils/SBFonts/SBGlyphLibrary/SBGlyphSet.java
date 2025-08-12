package com.daddyzilla.sbengine.sbcore.sbrenderingutils.SBFonts.SBGlyphLibrary;

public interface SBGlyphSet {
    int width();
    int height();
    int[] glyphRows(char ch);           // length == height(); MSB = leftmost pixel
    default int advance(int spacing) { return width() + spacing; }
}
