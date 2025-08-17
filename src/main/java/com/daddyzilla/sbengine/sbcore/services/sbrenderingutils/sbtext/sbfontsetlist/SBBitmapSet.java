package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist;

public interface SBBitmapSet {
    int width();
    int height();
    int[] BitmapRows(char ch);           // length == height(); MSB = leftmost pixel
    default int advance(int spacing) { return width() + spacing; }
}
