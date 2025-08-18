package com.daddyzilla.sbengine.sbcore.servicelayer.helpers;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

public final class CoreHelperImpl implements CoreHelper {

    @Override
    public SBGraphics2D g2d(SBRawImage target) {
        return (target == null) ? null : target.createGraphics();
    }

    @Override
    public IntRect2D rect(int x, int y, int w, int h) {
        return new IntRect2D(x, y, w, h);
    }
}
