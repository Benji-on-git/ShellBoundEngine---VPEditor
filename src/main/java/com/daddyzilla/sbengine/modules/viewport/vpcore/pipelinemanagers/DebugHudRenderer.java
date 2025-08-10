package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;

import java.awt.*;

public class DebugHudRenderer {
    private static final boolean SHOW_WINDOW_CENTER = false;

    public void draw(Graphics2D g, Camera cam, int width, int height) {
        g.setColor(Color.WHITE);
        g.drawString("Zoom: " + String.format("%.2f", cam.getZoom()), 10, 20);
        g.drawString("Pos: (" + String.format("%.1f", cam.getX()) + ", " +
                               String.format("%.1f", cam.getY()) + ")", 10, 35);

        if (SHOW_WINDOW_CENTER) {
            g.setColor(Color.RED);
            int cx = width / 2, cy = height / 2;
            g.fillOval(cx - 3, cy - 3, 6, 6);
        }
    }
}
