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
