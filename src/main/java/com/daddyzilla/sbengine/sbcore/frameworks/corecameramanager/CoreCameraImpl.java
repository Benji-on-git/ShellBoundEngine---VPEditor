/**
 * ============================================================
 *  SBEngine – CoreCameraImpl
 * ============================================================
 *  Layer: Frameworks / CoreCameraManager
 *
 *  Purpose
 *  -------
 *  Default, lightweight implementation of {@link CoreCameraContract}.
 *  Provides a simple engine-facing camera for use in SBCore logic
 *  (layers, overlays, thumbnails, renderers) without importing
 *  editor-specific camera classes.
 *
 *  What it defines
 *  ---------------
 *  • Position:
 *      - {@link #setPosition(float, float)}
 *      - {@link #translate(float, float)}
 *      - {@link #getX()}, {@link #getY()}
 *
 *  • Zoom:
 *      - {@link #setZoom(float)} – clamps to >0 (optionally min/max).
 *      - {@link #getZoom()}
 *      - Constants:
 *          {@link #MIN_ZOOM} = 0.1f  
 *          {@link #MAX_ZOOM} = 10.0f
 *
 *  • Viewport:
 *      - {@link #setViewportSize(float, float)} – clamps to ≥1.
 *      - {@link #getViewportWidth()}, {@link #getViewportHeight()}
 *
 *  Defaults
 *  --------
 *  • Initial position: (0,0)  
 *  • Initial zoom: 1.0f  
 *  • Initial viewport: 1×1
 *
 *  When to use
 *  -----------
 *  Use this class in any SBCore system that needs a functional
 *  camera but does not depend on editor UI. Examples:
 *    - Core rendering layers
 *    - Overlay systems (grid, axis)
 *    - Thumbnail generation
 *
 *  Thread-safety
 *  -------------
 *  Not synchronized. Intended for single-threaded use in the
 *  render/update loop.
 *
 *  Rationale
 *  ---------
 *  Provides a clean, minimal camera implementation that can be
 *  easily swapped, wrapped, or extended. Enforces safe defaults
 *  (non-zero zoom, ≥1 viewport dimensions) to avoid rendering
 *  errors in downstream systems.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager;

/**
 * Simple engine-facing camera implementation.
 * Use in SBCore logic (layers, overlays, thumbnails) instead of importing editor Camera.
 */
public class CoreCameraImpl implements CoreCameraContract {

    // ✅ Add these bounds
    public static final float MIN_ZOOM = 0.1f;
    public static final float MAX_ZOOM = 10.0f;

    private float x = 0f, y = 0f;
    private float zoom = 1f;
    private float viewportWidth = 1f, viewportHeight = 1f;

    @Override
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public float getX() {
        return x;
    }

    @Override
    public float getY() {
        return y;
    }

    @Override
    public void setZoom(float zoom) {
        this.zoom = Math.max(0.0001f, zoom); // Optional: use MIN_ZOOM here
    }

    @Override
    public float getZoom() {
        return zoom;
    }

    @Override
    public void setViewportSize(float width, float height) {
        this.viewportWidth = Math.max(1f, width);
        this.viewportHeight = Math.max(1f, height);
    }

    @Override
    public float getViewportWidth() {
        return viewportWidth;
    }

    @Override
    public float getViewportHeight() {
        return viewportHeight;
    }
    
    @Override
    public void translate(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

}
