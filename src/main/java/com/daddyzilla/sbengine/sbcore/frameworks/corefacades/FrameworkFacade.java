package com.daddyzilla.sbengine.sbcore.frameworks.corefacades;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.List;

public interface FrameworkFacade {
    /* World/Screen */
    record PointF(float x, float y) {}
    PointF worldToScreenF(float wx, float wy, CoreCameraContract cam, int sw, int sh);
    PointF screenToWorld(int sx, int sy, CoreCameraContract cam, int sw, int sh);
    IntRect2D worldRectToScreenRect(IntRect2D r, CoreCameraContract cam, int sw, int sh);
    float computeFramingZoom(int screenSize, float worldW, float worldH, float pad);

    /* Camera */
    void clampZoom(CoreCameraContract cam, float minZ, float maxZ);
    void setCenteredViewport(CoreCameraContract cam, float cx, float cy, float zoom, float viewW, float viewH);

    /* Layers (render + manage) */
    void renderLayer(CoreLayerContract layer, SBGraphics2D g, CoreCameraContract cam);
    boolean addLayer(CoreRenderable2D container, CoreLayerContract layer);
    boolean removeLayer(CoreRenderable2D container, CoreLayerContract layer);

    /* Images (commonly used ops) */
    SBRawImage scaleImageNN(SBRawImage src, int newW, int newH);
    SBRawImage applyOpacity(SBRawImage src, float opacity);
}
