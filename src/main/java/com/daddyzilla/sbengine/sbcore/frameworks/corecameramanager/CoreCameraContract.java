/**
 * ============================================================
 *  SBEngine – CoreCameraContract
 * ============================================================
 *  Layer: Frameworks / CoreCameraManager
 *
 *  Purpose
 *  -------
 *  Defines the abstract contract for camera functionality in
 *  SBEngine. Provides a minimal, engine-agnostic API that allows
 *  layers, overlays, and renderers to query and manipulate
 *  camera state without binding to UI/editor-specific classes.
 *
 *  What it defines
 *  ---------------
 *  • Position accessors:
 *      - {@link #getX()} / {@link #getY()}
 *      - {@link #setPosition(float, float)}
 *      - {@link #translate(float, float)} (relative movement)
 *
 *  • Zoom accessors:
 *      - {@link #getZoom()}
 *      - {@link #setZoom(float)}
 *
 *  • Viewport accessors:
 *      - {@link #getViewportWidth()} / {@link #getViewportHeight()}
 *      - {@link #setViewportSize(float, float)}
 *
 *  Usage
 *  -----
 *  Implementations (e.g. {@code CoreCameraImpl}) provide concrete
 *  storage and behavior. All rendering systems and controllers
 *  should consume this interface rather than concrete types:
 *
 *    CoreCameraContract cam = new CoreCameraImpl();
 *    cam.setViewportSize(1920, 1080);
 *    cam.setZoom(1.0f);
 *
 *  Rationale
 *  ---------
 *  By enforcing a lightweight contract, SBEngine ensures all
 *  camera-aware systems (scene graphs, overlays, input controllers)
 *  can operate against a unified API. This avoids coupling to
 *  editor/UI classes and makes cameras easily swappable or
 *  extensible in future modules.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager;

/**
 * Core camera contract used by layers, overlays, and other renderers.
 * Allows SBEngine core to interact with any camera without importing UI/editor classes.
 */
public interface CoreCameraContract {

    float getX();
    float getY();
    float getZoom();
    float getViewportWidth();
    float getViewportHeight();

    void setPosition(float x, float y);
    void setZoom(float zoom);
    void setViewportSize(float width, float height);

    // ✅ Add this:
    void translate(float dx, float dy);
}
