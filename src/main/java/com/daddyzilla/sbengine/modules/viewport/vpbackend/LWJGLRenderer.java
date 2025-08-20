package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import com.daddyzilla.sbengine.modules.viewport.vpcore.*;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.Renderable;

/** OpenGL back-end – not implemented yet. */
public class LWJGLRenderer implements RenderPass {

    @Override public void init(VPConfig cfg) {
        System.out.println("[LWJGLRenderer] Init – TODO");
    }

    @Override public void render(VPState st) { /* TODO – real GL render */ }

    @Override public void render(VPState st, Renderable... overlays) {
        /* For now just ignore overlays */
        render(st);
    }

    @Override public void shutdown() {
        System.out.println("[LWJGLRenderer] Shutdown");
    }
}
