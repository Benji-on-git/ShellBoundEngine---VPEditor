package com.daddyzilla.sbengine.modules.viewport.vpoverlays.world.layer;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayer;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * Thin wrapper around DefaultVPLayer configured as the top editable layer.
 * Transparent background by default so the GridLayer shows through.
 *
 * Adds pixel-stable, edge-based helpers for editor visuals:
 *  - drawWorldVQuad / drawWorldHQuad
 *  - drawWorldRectOutlinePx (N px outline)
 *  - drawWorldLineXPx / drawWorldLineYPx (fixed-px guides)
 *
 * These use the same technique as TileLayer: project both edges and fill the integer difference.
 * That keeps thickness perfect across pan/zoom with the shared Camera.
 */
public class GroundLayer extends CoreLayer {

    // Transparent bg (ARGB)
    private static final int TRANSPARENT = 0x00000000;

    public GroundLayer() {
        super("EditorLayer", TRANSPARENT);
    }

    public GroundLayer(String name) {
        super(name != null ? name : "EditorLayer", TRANSPARENT);
    }

    /* -------------------------------------------------------------
     * Edge-based helpers for pixel-stable editor drawing (world space)
     * ------------------------------------------------------------- */

    private static final float EPS = 1e-4f;

    /**
     * Draw a vertical world-space quad with world width/height.
     * (Use width = N/zoom for an N-pixel-thick vertical line.)
     */
    public static void drawWorldVQuad(SBGraphics2D g, CoreCameraContract cam,
                                      float xw, float yw, float ww, float hh, int argb) {
        final int screenW = g.width(), screenH = g.height();
        final float cx = cam.getX(), cy = cam.getY(), z = cam.getZoom();

        final int sx0 = (int) Math.floor((xw      - cx) * z + screenW * 0.5f + EPS);
        final int sx1 = (int) Math.floor((xw + ww - cx) * z + screenW * 0.5f + EPS);
        final int sy0 = (int) Math.floor((yw      - cy) * z + screenH * 0.5f + EPS);
        final int sy1 = (int) Math.floor((yw + hh - cy) * z + screenH * 0.5f + EPS);

        final int w = sx1 - sx0, h = sy1 - sy0;
        if (w <= 0 || h <= 0) return;
        // quick clip
        if (sx1 <= 0 || sy1 <= 0 || sx0 >= screenW || sy0 >= screenH) return;

        g.setColor(argb).fillRect(sx0, sy0, w, h);
    }

    /**
     * Draw a horizontal world-space quad with world width/height.
     * (Use height = N/zoom for an N-pixel-thick horizontal line.)
     */
    public static void drawWorldHQuad(SBGraphics2D g, CoreCameraContract cam,
                                      float xw, float yw, float ww, float hh, int argb) {
        // Same math as vertical; naming is semantic
        drawWorldVQuad(g, cam, xw, yw, ww, hh, argb);
    }

    /**
     * Draw a rectangle outline in world space with a fixed on-screen thickness (in pixels).
     * Outline is built from 4 quads; thickness stays visually constant with zoom.
     */
    public static void drawWorldRectOutlinePx(SBGraphics2D g, CoreCameraContract cam,
                                              float xw, float yw, float ww, float hh,
                                              int px, int argb) {
        if (px <= 0) return;
        final float z = Math.max(1e-6f, cam.getZoom());
        final float t = px / z; // world thickness for px screen pixels

        // Left & right
        drawWorldVQuad(g, cam, xw,        yw, t,  hh, argb);
        drawWorldVQuad(g, cam, xw + ww - t, yw, t,  hh, argb);

        // Top & bottom
        drawWorldHQuad(g, cam, xw,        yw, ww, t,  argb);
        drawWorldHQuad(g, cam, xw, yw + hh - t, ww, t,  argb);
    }

    /**
     * Draw a vertical guide at world x = gx with fixed on-screen thickness (px).
     * Height covers the current view by default; pass worldTop/worldHeight if needed.
     */
    public static void drawWorldLineXPx(SBGraphics2D g, CoreCameraContract cam,
                                        float gx, int px, int argb) {
        if (px <= 0) return;
        final float z = Math.max(1e-6f, cam.getZoom());
        final float t = px / z; // world thickness
        // Cover the visible world vertically
        final float worldH = g.height() / z;
        final float worldTop = cam.getY() - worldH * 0.5f;
        drawWorldVQuad(g, cam, gx, worldTop, t, worldH, argb);
    }

    /**
     * Draw a horizontal guide at world y = gy with fixed on-screen thickness (px).
     * Width covers the current view by default; pass worldLeft/worldWidth if needed.
     */
    public static void drawWorldLineYPx(SBGraphics2D g, CoreCameraContract cam,
                                        float gy, int px, int argb) {
        if (px <= 0) return;
        final float z = Math.max(1e-6f, cam.getZoom());
        final float t = px / z; // world thickness
        // Cover the visible world horizontally
        final float worldW = g.width() / z;
        final float worldLeft = cam.getX() - worldW * 0.5f;
        drawWorldHQuad(g, cam, worldLeft, gy, worldW, t, argb);
    }
}
