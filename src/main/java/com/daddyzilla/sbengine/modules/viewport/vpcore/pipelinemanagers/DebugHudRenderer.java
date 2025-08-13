package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.SBTextRenderer;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;

public class DebugHudRenderer {
    private static final boolean SHOW_WINDOW_CENTER = false;

    public void draw(SBGraphics2D g, Camera cam, int width, int height) {
        String zoom = String.format("%.2f", cam.getZoom());
        String pos  = String.format("%.1f", cam.getX()) + "," + String.format("%.1f", cam.getY());

        SBTextRenderer.drawTextColored(g, "zoom " + zoom, 10, 14, 0xFFFFFFFF);
        SBTextRenderer.drawTextColored(g, "pos  " + pos,  10, 26, 0xFFFFFFFF);

        if (SHOW_WINDOW_CENTER) {
            g.setColor(255, 0, 0, 255);
            int cx = width / 2, cy = height / 2;
            g.fillRect(cx - 3, cy - 3, 6, 6);
        }
    }
}
