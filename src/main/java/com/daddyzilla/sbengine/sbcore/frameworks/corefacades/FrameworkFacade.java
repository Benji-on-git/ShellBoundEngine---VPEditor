/**
 * ============================================================
 *  SBEngine – FrameworkFacade
 * ============================================================
 *  Layer: Frameworks / CoreFacades
 *
 *  Purpose
 *  -------
 *  Defines the high-level facade API for core framework services.
 *  Provides a stable, engine-facing contract for world/screen math,
 *  camera utilities, layer management, and common image operations.
 *  Allows plugins, modules, and higher-level systems to access core
 *  functionality without binding to implementation classes.
 *
 *  What it defines
 *  ---------------
 *  • World/Screen math:
 *      - {@link #worldToScreenF(float, float, CoreCameraContract, int, int)}
 *      - {@link #screenToWorld(int, int, CoreCameraContract, int, int)}
 *      - {@link #worldRectToScreenRect(IntRect2D, CoreCameraContract, int, int)}
 *      - {@link #computeFramingZoom(int, float, float, float)}
 *
 *  • Camera helpers:
 *      - {@link #clampZoom(CoreCameraContract, float, float)}
 *      - {@link #setCenteredViewport(CoreCameraContract, float, float, float, float, float)}
 *
 *  • Layer rendering/management:
 *      - {@link #renderLayer(CoreLayerContract, SBGraphics2D, CoreCameraContract)}
 *      - {@link #addLayer(CoreRenderable2D, CoreLayerContract)}
 *      - {@link #removeLayer(CoreRenderable2D, CoreLayerContract)}
 *
 *  • Image utilities:
 *      - {@link #scaleImageNN(SBRawImage, int, int)} (nearest-neighbor scaling)
 *      - {@link #applyOpacity(SBRawImage, float)} (alpha modulation)
 *
 *  Nested Types
 *  ------------
 *  • {@code record PointF(float x, float y)}  
 *    Lightweight float coordinate record used for projection results.
 *
 *  Usage
 *  -----
 *  All higher-level code should depend on this interface:
 *
 *    FrameworkFacade f = accessManager.resolve(FrameworkFacade.class);
 *    FrameworkFacade.PointF pt = f.worldToScreenF(wx, wy, cam, sw, sh);
 *    f.renderLayer(layer, g, cam);
 *
 *  Rationale
 *  ---------
 *  Acts as a unified, minimal facade over diverse core systems
 *  (camera, layers, rendering, images). This enforces loose coupling,
 *  simplifies testability, and makes it easier to evolve the engine’s
 *  internals without breaking external modules or plugins.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corefacades;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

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
