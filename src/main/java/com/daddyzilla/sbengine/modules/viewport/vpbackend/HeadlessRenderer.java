package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import com.daddyzilla.sbengine.modules.viewport.vpcore.*;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;

/** CLI / test renderer – no graphics output. */
public class HeadlessRenderer implements RenderPass {

    @Override public void init(VPConfig cfg) {
        System.out.println("[HeadlessRenderer] Init (no visual output)");
    }

    @Override public void render(VPState st) {      // no overlays
        System.out.println("[HeadlessRenderer] Tick  " + st.getTimeElapsed());
    }

    @Override public void render(VPState st, CoreRenderable2D... ov) {  // with overlays
        render(st);                                               // same behaviour
    }

    @Override public void shutdown() {
        System.out.println("[HeadlessRenderer] Shutdown");
    }
}
