package com.daddyzilla.sbengine.modules.viewport.vpoverlays.hud;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbtextrenderer.SBTextRenderer;

public class DebugHudRenderer {
    private static final boolean SHOW_WINDOW_CENTER = false;

    // HUD config
    private static final int SCALE = 2;
    private static final int PAD = 8;
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_POS  = 0xFF00FF00;
    private static final int COLOR_MUTED= 0xFFCCCCCC;

    private boolean enabled = true;
    public void setEnabled(boolean v) { enabled = v; }
    public void toggle() { enabled = !enabled; }

    /** Original API (kept): shows position + zoom. */
    public void draw(SBGraphics2D g, Camera cam, int width, int height) {
        if (!enabled) return;

        // Top-left: Position
        String pos = "POS: " + String.format("%.1f", cam.getX()) + "," + String.format("%.1f", cam.getY());
        SBTextRenderer.drawText(g, pos, PAD, PAD, SCALE, COLOR_TEXT);

        // Top-right: Zoom (right-aligned)
        String z = "ZOOM: " + String.format("%.2fx", cam.getZoom());
        int[] mZ = SBTextRenderer.measure(z, SCALE);
        SBTextRenderer.drawText(g, z, width - PAD - mZ[0], PAD, SCALE, COLOR_TEXT);

        // Optional window center dot
        if (SHOW_WINDOW_CENTER) {
            g.setColor(255, 0, 0, 255);
            int cx = width / 2, cy = height / 2;
            g.fillRect(cx - 3, cy - 3, 6, 6);
        }
    }

    /** Optional richer HUD: adds FPS + tool/layer names while keeping the original method intact. */
    public void draw(SBGraphics2D g, Camera cam, int width, int height, float fps, String toolName, String layerName) {
        if (!enabled) return;

        // Top-left: FPS
        SBTextRenderer.drawText(g, "FPS: " + String.format("%.1f", fps), PAD, PAD, SCALE, COLOR_TEXT);

        // Top-right: Zoom (right-aligned)
        String z = "ZOOM: " + String.format("%.2fx", cam.getZoom());
        int[] mZ = SBTextRenderer.measure(z, SCALE);
        SBTextRenderer.drawText(g, z, width - PAD - mZ[0], PAD, SCALE, COLOR_TEXT);

        // Bottom-left: Camera + layer/tool
        int lineH = SBTextRenderer.measure("A", SCALE)[1];
        int by = height - PAD - lineH * 2;

        String camStr = "CAM: X " + String.format("%.1f", cam.getX()) + "  Y " + String.format("%.1f", cam.getY());
        SBTextRenderer.drawText(g, camStr, PAD, by, SCALE, COLOR_POS);

        SBTextRenderer.drawText(g, "LAYER: " + layerName + "   TOOL: " + toolName,
                                PAD, by + lineH, SCALE, COLOR_MUTED);

        if (SHOW_WINDOW_CENTER) {
            g.setColor(255, 0, 0, 255);
            int cx = width / 2, cy = height / 2;
            g.fillRect(cx - 3, cy - 3, 6, 6);
        }
    }
}
