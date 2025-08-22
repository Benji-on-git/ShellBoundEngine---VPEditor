package com.daddyzilla.sbengine.sbcore.frameworks.corefacades;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.*;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.List;

public final class FrameworkFacadeImpl implements FrameworkFacade {

    @Override
    public PointF worldToScreenF(float wx, float wy, CoreCameraContract cam, int sw, int sh) {
        var p = WorldScreenUtils.worldToScreenF(wx, wy, cam, sw, sh);
        return new PointF(p.x, p.y);
    }

    @Override
    public PointF screenToWorld(int sx, int sy, CoreCameraContract cam, int sw, int sh) {
        var p = WorldScreenUtils.screenToWorld(sx, sy, cam, sw, sh);
        return new PointF(p.x, p.y);
    }

    @Override
    public IntRect2D worldRectToScreenRect(IntRect2D r, CoreCameraContract cam, int sw, int sh) {
        return WorldScreenUtils.worldRectToScreenRect(r, cam, sw, sh);
    }

    @Override
    public float computeFramingZoom(int screenSize, float worldW, float worldH, float pad) {
        return WorldSpaceUtils.computeFramingZoom(screenSize, worldW, worldH, pad);
    }

    @Override
    public void clampZoom(CoreCameraContract cam, float minZ, float maxZ) {
        CameraUtils.clampZoom(cam, minZ, maxZ);
    }

    @Override
    public void setCenteredViewport(CoreCameraContract cam, float cx, float cy, float zoom, float viewW, float viewH) {
        CameraUtils.setCenteredViewport(cam, cx, cy, zoom, viewW, viewH);
    }

    @Override
    public void renderLayer(CoreLayerContract layer, SBGraphics2D g, CoreCameraContract cam) {
        LayerRenderUtils.renderLayer(layer, g, cam);
    }

    @Override
    public boolean addLayer(CoreRenderable2D container, CoreLayerContract layer) {
        return LayerRenderUtils.addLayer(container, layer);
    }

    @Override
    public boolean removeLayer(CoreRenderable2D container, CoreLayerContract layer) {
        return LayerRenderUtils.removeLayer(container, layer);
    }

    @Override
    public SBRawImage scaleImageNN(SBRawImage src, int newW, int newH) {
        return ImageUtils.scaleImageNN(src, newW, newH);
    }

    @Override
    public SBRawImage applyOpacity(SBRawImage src, float opacity) {
        return ImageUtils.applyOpacity(src, opacity);
    }
}
