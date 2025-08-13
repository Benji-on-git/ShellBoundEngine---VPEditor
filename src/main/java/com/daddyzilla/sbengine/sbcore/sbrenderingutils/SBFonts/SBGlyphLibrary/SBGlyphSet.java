package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbfonts.sbglyphlibrary;

public interface SBGlyphSet {
    int width();
    int height();
    int[] glyphRows(char ch);           // length == height(); MSB = leftmost pixel
    default int advance(int spacing) { return width() + spacing; }
}
