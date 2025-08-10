package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;

public class CameraViewportManager {
    public void sync(Camera camera, int width, int height) {
        if (camera != null) {
            camera.setViewportSize(width, height);
        }
    }
}
