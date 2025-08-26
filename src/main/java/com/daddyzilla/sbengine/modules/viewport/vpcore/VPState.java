package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;

/**
 * Viewport state container: holds scene graph, camera, and backbuffer.
 */
public class VPState {
    private float timeElapsed = 0;

    // Essential render state
    private final CoreSceneGraph2D scene = new CoreSceneGraph2D();
    private final CoreCameraContract camera = new CoreCameraImpl();
    private RawImage backbuffer;

    public float getTimeElapsed() { return timeElapsed; }
    public void setTimeElapsed(float timeElapsed) { this.timeElapsed = timeElapsed; }

    public CoreSceneGraph2D getScene() { return scene; }
    public CoreCameraContract getCamera() { return camera; }

    public RawImage getBackbuffer() { return backbuffer; }
    public void setBackbuffer(RawImage buf) { this.backbuffer = buf; }
}
