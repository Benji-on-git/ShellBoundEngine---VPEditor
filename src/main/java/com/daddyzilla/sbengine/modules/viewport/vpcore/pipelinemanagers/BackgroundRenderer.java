package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import java.awt.*;

public class BackgroundRenderer {
    public void clear(Graphics2D g, int w, int h, Color bg) {
        g.setColor(bg);
        g.fillRect(0, 0, w, h);
    }
}
