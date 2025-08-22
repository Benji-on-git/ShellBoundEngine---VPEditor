/**
 * ============================================================
 *  SBEngine – FrameworkFacadeImpl
 * ============================================================
 *  Layer: Frameworks / CoreFacades
 *
 *  Purpose
 *  -------
 *  Concrete implementation of {@link FrameworkFacade}. Bridges
 *  high-level facade calls to the appropriate utility classes in
 *  {@code sbcore.helpers.coreutils}, ensuring that all world/screen
 *  math, camera utilities, layer management, and image operations
 *  are routed through centralized helpers.
 *
 *  What it implements
 *  ------------------
 *  • World/Screen math:
 *      - {@link #worldToScreenF(float, float, CoreCameraContract, int, int)}
 *        → delegates to {@link WorldScreenUtils#worldToScreenF}.
 *      - {@link #screenToWorld(int, int, CoreCameraContract, int, int)}
 *        → delegates to {@link WorldScreenUtils#screenToWorld}.
 *      - {@link #worldRectToScreenRect(IntRect2D, CoreCameraContract, int, int)}
 *        → delegates to {@link WorldScreenUtils#worldRectToScreenRect}.
 *      - {@link #computeFramingZoom(int, float, float, float)}
 *        → delegates to {@link WorldSpaceUtils#computeFramingZoom}.
 *
 *  • Camera helpers:
 *      - {@link #clampZoom(CoreCameraContract, float, float)}
 *        → delegates to {@link CameraUtils#clampZoom}.
 *      - {@link #setCenteredViewport(CoreCameraContract, float, float, float, float, float)}
 *        → delegates to {@link CameraUtils#setCenteredViewport}.
 *
 *  • Layer rendering/management:
 *      - {@link #renderLayer(CoreLayerContract, SBGraphics2D, CoreCameraContract)}
 *        → delegates to {@link LayerRenderUtils#renderLayer}.
 *      - {@link #addLayer(CoreRenderable2D, CoreLayerContract)}
 *        → delegates to {@link LayerRenderUtils#addLayer}.
 *      - {@link #removeLayer(CoreRenderable2D, CoreLayerContract)}
 *        → delegates to {@link LayerRenderUtils#removeLayer}.
 *
 *  • Image utilities:
 *      - {@link #scaleImageNN(SBRawImage, int, int)}
 *        → delegates to {@link ImageUtils#scaleImageNN}.
 *      - {@link #applyOpacity(SBRawImage, float)}
 *        → delegates to {@link ImageUtils#applyOpacity}.
 *
 *  Usage
 *  -----
 *  This class is not used directly; it is installed into the
 *  {@link com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager}
 *  during bootstrap via {@link com.daddyzilla.sbengine.sbcore.bootstrap.Initializers.FrameworkInitializer}.
 *  Once installed, modules and plugins resolve the facade through
 *  the {@link FrameworkFacade} interface:
 *
 *    FrameworkFacade f = accessManager.resolve(FrameworkFacade.class);
 *    f.renderLayer(layer, g, cam);
 *
 *  Rationale
 *  ---------
 *  Keeps the implementation details isolated in utility classes
 *  while exposing a clean, minimal facade API to the rest of the
 *  engine. This ensures SBEngine modules depend only on the
 *  stable facade contract, not on specific helper classes.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corefacades;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.*;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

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
