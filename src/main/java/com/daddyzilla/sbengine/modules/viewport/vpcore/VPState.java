package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

/**
 * Viewport state container: holds scene graph, camera, and backbuffer.
 */
public class VPState {
    private float timeElapsed = 0;

    // Essential render state
    private final CoreSceneGraph2D scene = new CoreSceneGraph2D();
    private final CoreCameraContract camera = new CoreCameraImpl();
    private SBRawImage backbuffer;

    public float getTimeElapsed() { return timeElapsed; }
    public void setTimeElapsed(float timeElapsed) { this.timeElapsed = timeElapsed; }

    public CoreSceneGraph2D getScene() { return scene; }
    public CoreCameraContract getCamera() { return camera; }

    public SBRawImage getBackbuffer() { return backbuffer; }
    public void setBackbuffer(SBRawImage buf) { this.backbuffer = buf; }
}
