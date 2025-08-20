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
