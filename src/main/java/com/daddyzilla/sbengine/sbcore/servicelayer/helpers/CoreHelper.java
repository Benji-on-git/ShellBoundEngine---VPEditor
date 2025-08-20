package com.daddyzilla.sbengine.sbcore.servicelayer.helpers;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;


public interface CoreHelper {

    /** Create a 2D graphics context for a target image. */
    SBGraphics2D g2d(SBRawImage target);

    /** Rectangle factory (world or screen; caller decides). */
    IntRect2D rect(int x, int y, int w, int h);

    /** Optional: a minimal default camera if you need one. */
    default CoreCameraContract defaultCamera() {
        return new CoreCameraImpl () {
            @Override public float getX()    { return 0f; }
            @Override public float getY()    { return 0f; }
            @Override public float getZoom() { return 1f; }
        };
    }
}
