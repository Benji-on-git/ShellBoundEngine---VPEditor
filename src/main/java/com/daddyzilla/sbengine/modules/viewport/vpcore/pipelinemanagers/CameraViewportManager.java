package com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;

/** Binds a camera’s viewport size using SBAccess shorthand. */
public class CameraViewportManager {
    public void sync(Object camera, int width, int height) {
        // canonical; all your aliases resolve to this via CameraViewportShorthand.init()
        SBAccess.use("Camsize", camera, width, height);
    }
}
