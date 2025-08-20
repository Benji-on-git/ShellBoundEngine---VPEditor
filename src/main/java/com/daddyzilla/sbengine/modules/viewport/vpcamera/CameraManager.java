package com.daddyzilla.sbengine.modules.viewport.vpcamera;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;

/**
 * Centralised manager for a shared Camera instance.
 * All viewport layers should use this single camera
 * so zoom and pan remain in sync.
 */
public class CameraManager {

    private final CoreCameraContract camera;

    public CameraManager(int initialW, int initialH) {
        this.camera = new CoreCameraImpl();
        camera.setViewportSize(initialW, initialH);
        camera.setPosition(0, 0);
        camera.setZoom(1.0f);
    }

    /** Returns the single camera instance. */
    public CoreCameraContract getCamera() { return camera; }

    /** Resize viewport for ALL systems using this camera. */
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        if ((int)camera.getViewportWidth() == width && (int)camera.getViewportHeight() == height) return;
        camera.setViewportSize(width, height);
    }

    /** Convenience: center on origin. */
    public void centerOnOrigin() { camera.setPosition(0f, 0f); }

    /** Convenience: reset to (0,0) @ 1.0x. */
    public void resetView() {
        camera.setPosition(0f, 0f);
        camera.setZoom(1.0f);
    }

    public int getViewportWidth()  { return (int)camera.getViewportWidth(); }
    public int getViewportHeight() { return (int)camera.getViewportHeight(); }
}
