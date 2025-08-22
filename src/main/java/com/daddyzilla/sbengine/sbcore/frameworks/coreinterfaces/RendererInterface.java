package com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

public interface RendererInterface {
    void drawImage(SBRawImage dst, SBRawImage img, int x, int y, int w, int h);
    void fillRect (SBRawImage dst, int x, int y, int w, int h, int argb);
    void drawText (SBRawImage dst, int x, int y, String text, int argb, int scale);
}
