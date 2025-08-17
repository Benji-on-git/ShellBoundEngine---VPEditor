package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

public class OverlayRenderer {
    public void render(SBGraphics2D g, Renderable[] overlays, Camera camera, EditorToolManager toolManager) {
        if (overlays != null) {
            for (Renderable r : overlays) {
                if (r != null) r.render(g, camera);
            }
        }
        if (toolManager != null) {
            toolManager.renderOverlay(g); // update signature in EditorToolManager if needed
        }
    }
}
