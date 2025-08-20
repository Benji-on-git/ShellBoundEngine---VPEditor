package com.daddyzilla.sbengine.modules.viewport.vpcamera;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;

/**
 * 2D/3D camera for viewport rendering. Supports position, zoom, and future 3D pitch/yaw control.
 * Implements SBAccess.Ext.Camera2D so VP only imports SBAccess.
 */
public class Camera implements CoreCameraContract, SBAccess.Ext.Camera2D {

    // === Core 2D position ===
    private float x = 0f;
    private float y = 0f;

    // === Zoom level ===
    private float zoom = 1.0f;

    // === 3D rotation (reserved for future) ===
    private float yaw = 0f;   // Horizontal rotation
    private float pitch = 0f; // Vertical tilt

    // === Viewport size (used for world/screen projection) ===
    private float viewportWidth = 800f;
    private float viewportHeight = 600f;

    // === Zoom bounds ===
    public static final float MIN_ZOOM = 0.1f;
    public static final float MAX_ZOOM = 10.0f;

    // === Movement ===
    public void move(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

    /** Translates the camera position by (dx, dy) in world-space. */
    public void translate(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

    // === Zoom controls ===
    public void zoomIn(float amount) {
        setZoom(zoom + amount);
    }

    public void zoomOut(float amount) {
        setZoom(zoom - amount);
    }

    // === Rotation controls (future 3D support) ===
    public void rotateYaw(float degrees)  { this.yaw   += degrees; }
    public void rotatePitch(float degrees){ this.pitch += degrees; }

    // === Setters (position/zoom) ===
    public void setPosition(float x, float y) { this.x = x; this.y = y; }

    public void setZoom(float zoom) {
        if (zoom < MIN_ZOOM) zoom = MIN_ZOOM;
        if (zoom > MAX_ZOOM) zoom = MAX_ZOOM;
        this.zoom = zoom;
    }

    public void setTransform(float x, float y, float zoom) {
        setPosition(x, y);
        setZoom(zoom);
    }

    // === Viewport size ===
    public void setViewportSize(float width, float height) {
        this.viewportWidth  = Math.max(1f, width);
        this.viewportHeight = Math.max(1f, height);
    }

    public float getViewportWidth()  { return viewportWidth; }
    public float getViewportHeight() { return viewportHeight; }

    // === Getters (SBCamera2D via SBAccess alias) ===
    @Override public float getX()    { return x; }
    @Override public float getY()    { return y; }
    @Override public float getZoom() { return zoom; }

    public float getYaw()   { return yaw; }
    public float getPitch() { return pitch; }

    // === Individual setters ===
    public void setX(float x)         { this.x = x; }
    public void setY(float y)         { this.y = y; }
    public void setYaw(float yaw)     { this.yaw = yaw; }
    public void setPitch(float pitch) { this.pitch = pitch; }

    @Override
    public String toString() {
        return "Camera{x=" + x + ", y=" + y + ", zoom=" + zoom +
               ", yaw=" + yaw + ", pitch=" + pitch +
               ", viewport=" + viewportWidth + "x" + viewportHeight + "}";
    }
}
