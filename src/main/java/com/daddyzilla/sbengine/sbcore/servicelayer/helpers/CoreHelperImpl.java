package com.daddyzilla.sbengine.sbcore.servicelayer.helpers;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbgeometry.IntRect2D;

public final class CoreHelperImpl implements CoreHelper {

    @Override
    public SBGraphics2D g2d(RawImage target) {
        return (target == null) ? null : target.createGraphics();
    }

    @Override
    public IntRect2D rect(int x, int y, int w, int h) {
        return new IntRect2D(x, y, w, h);
    }
}
