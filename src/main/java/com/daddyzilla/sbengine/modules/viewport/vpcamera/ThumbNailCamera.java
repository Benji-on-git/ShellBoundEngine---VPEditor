package com.daddyzilla.sbengine.modules.viewport.vpcamera;

import java.lang.reflect.Field;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;

/**
 * Dedicated camera for thumbnails.
 * - Frames world-space bounds with optional padding.
 * - Uses an UNCLAMPED zoom path so any content size can be fit into a tiny thumbnail.
 */
public class ThumbnailCamera extends CoreCameraImpl {

    public ThumbnailCamera() {
        super();
    }

    /**
     * Frame the given world-space bounds (pixels, not tiles) into the current viewport.
     * Uses an unclamped zoom so arbitrarily large content can be fit into a fixed-size thumbnail.
     *
     * @param bounds  world-space rect (x,y,w,h). If null/empty, no-op.
     * @param padding extra padding in world-space pixels (applied on all sides).
     */
    public void frameBounds(IntRect2D bounds, float padding) {
        if (bounds == null || bounds.width <= 0 || bounds.height <= 0) return;

        // Center on the bounds
        float cx = bounds.x + bounds.width * 0.5f;
        float cy = bounds.y + bounds.height * 0.5f;
        setPosition(cx, cy);

        // Pad in world units
        float paddedW = Math.max(1f, bounds.width + padding * 2f);
        float paddedH = Math.max(1f, bounds.height + padding * 2f);

        // Fit into current viewport
        float vpW = Math.max(1f, getViewportWidth());
        float vpH = Math.max(1f, getViewportHeight());
        float zoomX = vpW / paddedW;
        float zoomY = vpH / paddedH;

        // Slight margin so edges aren’t tight
        float zoom = Math.min(zoomX, zoomY) * 0.98f;
        if (zoom <= 0f) zoom = 0.000001f;

        // IMPORTANT: bypass Camera.setZoom() clamping so very small zooms are allowed
        setZoomUnclamped(zoom);
    }

    /**
     * Set zoom without MIN/MAX clamping (thumbnail-only).
     * Falls back to normal setZoom if reflection fails.
     */
    public void setZoomUnclamped(float z) {
        try {
            Field f = CoreCameraContract.class.getDeclaredField("zoom");
            f.setAccessible(true);
            f.setFloat(this, z);
        } catch (Throwable ignore) {
            // fallback: will clamp to MIN/MAX, which may crop extremely large content
            super.setZoom(z);
        }
    }
}
