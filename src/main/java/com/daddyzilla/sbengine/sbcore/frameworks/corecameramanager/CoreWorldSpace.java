package com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;

/**
 * Central utility for world-to-screen and screen-to-world coordinate conversions.
 * AWT-free: uses internal point records and IntRect2D.
 */
public class CoreWorldSpace {

    /** Immutable integer point. */
    public static final class PointI {
        public final int x, y;
        public PointI(int x, int y) { this.x = x; this.y = y; }
    }

    /** Immutable float point. */
    public static final class PointF {
        public final float x, y;
        public PointF(float x, float y) { this.x = x; this.y = y; }
    }

    /**
     * Projects a world coordinate to screen coordinate using the current camera.
     * The result is relative to the center of the screen.
     */
    public static PointI worldToScreen(float worldX, float worldY, CoreCameraContract cam, int screenWidth, int screenHeight) {
        float sx = (worldX - cam.getX()) * cam.getZoom() + screenWidth * 0.5f;
        float sy = (worldY - cam.getY()) * cam.getZoom() + screenHeight * 0.5f;
        return new PointI(Math.round(sx), Math.round(sy));
    }

    /**
     * Converts screen coordinate to world coordinate using the current camera.
     */
    public static PointF screenToWorld(int screenX, int screenY, CoreCameraContract cam, int screenWidth, int screenHeight) {
        float wx = (screenX - screenWidth * 0.5f) / cam.getZoom() + cam.getX();
        float wy = (screenY - screenHeight * 0.5f) / cam.getZoom() + cam.getY();
        return new PointF(wx, wy);
    }

    /**
     * Overload that uses the camera's viewport dimensions.
     */
    public static PointF screenToWorld(CoreCameraContract cam, int screenX, int screenY) {
        return screenToWorld(
                screenX, screenY,
                cam,
                (int) cam.getViewportWidth(),
                (int) cam.getViewportHeight()
        );
    }

    /**
     * Converts a world-space delta (dx, dy) into screen-space pixel offset.
     * Useful for drawing overlays or spacing guides.
     */
    public static PointI getScreenOffsetForWorldPoint(CoreCameraContract cam, float dx, float dy, float dz) {
        int px = Math.round(dx * cam.getZoom());
        int py = Math.round(dy * cam.getZoom());
        return new PointI(px, py);
    }

    /**
     * Converts a world-space rectangle to a screen-space rectangle.
     * Applies zoom and camera offset. Screen width/height are required for centering.
     */
    public static IntRect2D worldRectToScreenRect(IntRect2D worldRect, CoreCameraContract cam, int screenW, int screenH) {
        if (worldRect == null || worldRect.isEmpty()) return IntRect2D.empty();

        float z = cam.getZoom();
        int sx = Math.round((worldRect.x - cam.getX()) * z + screenW * 0.5f);
        int sy = Math.round((worldRect.y - cam.getY()) * z + screenH * 0.5f);
        int sw = Math.round(worldRect.width  * z);
        int sh = Math.round(worldRect.height * z);
        return IntRect2D.of(sx, sy, sw, sh);
    }

    /** Float-based world→screen (no rounding). */
    public static PointF worldToScreenF(float worldX, float worldY, CoreCameraContract cam, int screenWidth, int screenHeight) {
        float sx = (worldX - cam.getX()) * cam.getZoom() + screenWidth  * 0.5f;
        float sy = (worldY - cam.getY()) * cam.getZoom() + screenHeight * 0.5f;
        return new PointF(sx, sy);
    }

    public static PointF worldToScreenF(float worldX, float worldY, CoreCameraContract cam) {
        return worldToScreenF(
                worldX, worldY, cam,
                (int) cam.getViewportWidth(),
                (int) cam.getViewportHeight()
        );
    }
}
