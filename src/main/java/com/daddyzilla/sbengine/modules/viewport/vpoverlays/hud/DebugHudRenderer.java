package com.daddyzilla.sbengine.modules.viewport.vpoverlays.hud;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;

public class DebugHudRenderer {
    private static final boolean SHOW_WINDOW_CENTER = false;

    // HUD config
    private static final int SCALE = 2;
    private static final int PAD = 8;
    private static final int COLOR_TEXT  = 0xFFFFFFFF;
    private static final int COLOR_POS   = 0xFF00FF00;
    private static final int COLOR_MUTED = 0xFFCCCCCC;

    private boolean enabled = true;
    public void setEnabled(boolean v) { enabled = v; }
    public void toggle() { enabled = !enabled; }

    /** Original API (unchanged): shows position + zoom. */
    public void draw(
        com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D g,
        com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract cam,
        int width,
        int height
    ) {
        if (!enabled) return;

        // Top-left: Position
        String pos = "POS: " + String.format("%.1f", cam.getX()) + "," + String.format("%.1f", cam.getY());
        SBAccess.use("text.draw", g, pos, PAD, PAD, SCALE, COLOR_TEXT);

        // Top-right: Zoom (right-aligned)
        String z = "ZOOM: " + String.format("%.2fx", cam.getZoom());
        int[] mZ = SBAccess.use(int[].class, "text.measure", z, SCALE);
        int zx = width - PAD - (mZ != null ? mZ[0] : 0);
        SBAccess.use("text.draw", g, z, zx, PAD, SCALE, COLOR_TEXT);

        // Optional window center dot
        if (SHOW_WINDOW_CENTER) {
            SBAccess.use("g2d.setColor", g, 0xFFFF0000);
            int cx = width / 2, cy = height / 2;
            SBAccess.use("g2d.fillRect", g, cx - 3, cy - 3, 6, 6);
        }
    }

    /** Original richer HUD (unchanged signature). */
    public void draw(
        com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D g,
        com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract cam,
        int width,
        int height,
        float fps,
        String toolName,
        String layerName
    ) {
        if (!enabled) return;

        // Top-left: FPS
        SBAccess.use("text.draw", g, "FPS: " + String.format("%.1f", fps), PAD, PAD, SCALE, COLOR_TEXT);

        // Top-right: Zoom (right-aligned)
        String z = "ZOOM: " + String.format("%.2fx", cam.getZoom());
        int[] mZ = SBAccess.use(int[].class, "text.measure", z, SCALE);
        int zx = width - PAD - (mZ != null ? mZ[0] : 0);
        SBAccess.use("text.draw", g, z, zx, PAD, SCALE, COLOR_TEXT);

        // Bottom-left: Camera + layer/tool
        int lineH = SBAccess.use(int[].class, "text.measure", "A", SCALE)[1];
        int by = height - PAD - lineH * 2;

        String camStr = "CAM: X " + String.format("%.1f", cam.getX()) + "  Y " + String.format("%.1f", cam.getY());
        SBAccess.use("text.draw", g, camStr, PAD, by, SCALE, COLOR_POS);

        SBAccess.use("text.draw", g, "LAYER: " + layerName + "   TOOL: " + toolName,
                     PAD, by + lineH, SCALE, COLOR_MUTED);

        if (SHOW_WINDOW_CENTER) {
            SBAccess.use("g2d.setColor", g, 0xFFFF0000);
            int cx = width / 2, cy = height / 2;
            SBAccess.use("g2d.fillRect", g, cx - 3, cy - 3, 6, 6);
        }
    }
}
