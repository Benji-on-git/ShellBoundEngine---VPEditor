package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import com.daddyzilla.sbengine.modules.viewport.vpcore.*;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;

/** OpenGL back-end – not implemented yet. */
public class LWJGLRenderer implements RenderPass {

    @Override public void init(VPConfig cfg) {
        System.out.println("[LWJGLRenderer] Init – TODO");
    }

    @Override public void render(VPState st) { /* TODO – real GL render */ }

    @Override public void render(VPState st, CoreRenderable2D... overlays) {
        /* For now just ignore overlays */
        render(st);
    }

    @Override public void shutdown() {
        System.out.println("[LWJGLRenderer] Shutdown");
    }
}
