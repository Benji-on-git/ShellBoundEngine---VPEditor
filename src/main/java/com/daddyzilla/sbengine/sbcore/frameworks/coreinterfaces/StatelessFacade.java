package com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;

public interface StatelessFacade {
    // Keep this intentionally small; add only when you truly need DI/access via AccessManager
    record PointF(float x, float y) {}

    PointF worldToScreenF(float wx, float wy, CoreCameraContract cam, int sw, int sh);
    PointF screenToWorld(int sx, int sy, CoreCameraContract cam, int sw, int sh);

    float  computeFramingZoom(int screenSize, float worldW, float worldH, float pad);
    IntRect2D worldRectToScreenRect(IntRect2D r, CoreCameraContract cam, int sw, int sh);
}
