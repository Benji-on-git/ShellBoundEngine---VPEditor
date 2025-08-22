/**
 * ============================================================
 *  SBEngine – StatelessFacade
 * ============================================================
 *  Layer: Frameworks / CoreInterfaces
 *
 *  Purpose
 *  -------
 *  Defines a minimal, dependency-light facade for common math and
 *  projection utilities that do not require persistent state.
 *  Intended for direct use through {@link com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager}
 *  when only basic world/screen conversions or zoom calculations
 *  are needed.
 *
 *  What it defines
 *  ---------------
 *  • Immutable record:
 *      - {@code PointF(float x, float y)} → lightweight float coordinate.
 *
 *  • World/Screen conversions:
 *      - {@link #worldToScreenF(float, float, CoreCameraContract, int, int)}
 *      - {@link #screenToWorld(int, int, CoreCameraContract, int, int)}
 *
 *  • Zoom and rectangle helpers:
 *      - {@link #computeFramingZoom(int, float, float, float)}  
 *        Computes zoom factor required to fit a world rect in screen space.
 *      - {@link #worldRectToScreenRect(IntRect2D, CoreCameraContract, int, int)}  
 *        Converts a world-space rectangle to screen-space rectangle.
 *
 *  Usage
 *  -----
 *    StatelessFacade sf = accessManager.resolve(StatelessFacade.class);
 *    StatelessFacade.PointF pt = sf.worldToScreenF(wx, wy, cam, sw, sh);
 *
 *  When to use
 *  -----------
 *  • Projection math that doesn’t require full framework facades.  
 *  • Lightweight DI entry point for scripts and plugins.  
 *  • Situations where camera/world math is needed without rendering.
 *
 *  Rationale
 *  ---------
 *  Provides a clean, small-surface API for core geometric helpers
 *  that are widely used across SBEngine. Keeps the access layer
 *  lightweight, making it easy to inject these utilities wherever
 *  needed without binding to large subsystems.
 * ============================================================
 */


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
