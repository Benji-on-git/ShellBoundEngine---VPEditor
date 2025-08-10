package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;

import java.awt.*;

/**
 * Central utility for world-to-screen and screen-to-world coordinate conversions.
 * Used to standardize projection math across rendering and tools.
 */
public class VPWorldspace {

    /**
     * Projects a world coordinate to screen coordinate using the current camera.
     * The result is relative to the center of the screen.
     */
    public static Point worldToScreen(float worldX, float worldY, Camera cam, int screenWidth, int screenHeight) {
        float screenX = (worldX - cam.getX()) * cam.getZoom() + screenWidth / 2f;
        float screenY = (worldY - cam.getY()) * cam.getZoom() + screenHeight / 2f;
        return new Point(Math.round(screenX), Math.round(screenY));
    }

    /**
     * Converts screen coordinate to world coordinate using the current camera.
     */
    public static Point.Float screenToWorld(int screenX, int screenY, Camera cam, int screenWidth, int screenHeight) {
        float worldX = (screenX - screenWidth / 2f) / cam.getZoom() + cam.getX();
        float worldY = (screenY - screenHeight / 2f) / cam.getZoom() + cam.getY();
        return new Point.Float(worldX, worldY);
    }

    /**
     * ✅ Overload that uses the camera's viewport dimensions.
     * Can be used directly when width and height are set via the controller.
     */
    public static Point.Float screenToWorld(Camera cam, int screenX, int screenY) {
        return screenToWorld(screenX, screenY,
                cam,
                (int) cam.getViewportWidth(),
                (int) cam.getViewportHeight());
    }

    /**
     * Converts a world-space delta (dx, dy) into screen-space pixel offset.
     * Useful for drawing overlays or spacing guides.
     */
    public static Point getScreenOffsetForWorldPoint(Camera cam, float dx, float dy, float dz) {
        int px = Math.round(dx * cam.getZoom());
        int py = Math.round(dy * cam.getZoom());
        return new Point(px, py);
    }

    /**
     * Converts a world-space rectangle to screen-space rectangle.
     * Applies zoom and camera offset. Screen width/height is required for proper centering.
     */
    public static Rectangle worldRectToScreenRect(Rectangle worldRect, Camera cam, int screenW, int screenH) {
        float zoom = cam.getZoom();

        int screenX = Math.round((worldRect.x - cam.getX()) * zoom + screenW / 2f);
        int screenY = Math.round((worldRect.y - cam.getY()) * zoom + screenH / 2f);
        int screenWdt = Math.round(worldRect.width * zoom);
        int screenHgt = Math.round(worldRect.height * zoom);

        return new Rectangle(screenX, screenY, screenWdt, screenHgt);
    }
     // float-based (no rounding)
    public static java.awt.geom.Point2D.Float worldToScreenF(float worldX, float worldY, Camera cam, int screenWidth, int screenHeight) {
        float screenX = (worldX - cam.getX()) * cam.getZoom() + screenWidth  * 0.5f;
        float screenY = (worldY - cam.getY()) * cam.getZoom() + screenHeight * 0.5f;
        return new java.awt.geom.Point2D.Float(screenX, screenY);
    }

    public static java.awt.geom.Point2D.Float worldToScreenF(float worldX, float worldY, Camera cam) {
        return worldToScreenF(
            worldX, worldY, cam,
            (int)cam.getViewportWidth(),
            (int)cam.getViewportHeight()
        );
    }
}
