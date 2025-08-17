package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBSceneGraph;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

public class SceneRenderer {
    public void render(SBGraphics2D g, SBSceneGraph scene, Camera camera) {
        if (scene != null && camera != null) {
            scene.render(g, camera);
        }
    }
}
