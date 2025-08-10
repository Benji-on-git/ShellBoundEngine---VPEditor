package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import java.util.function.Consumer;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NewSBDrawList;
import com.daddyzilla.sbengine.sbcore.NEWsbgpu.NEWSBGPUBackend;

/**
 * Small helper to build a frame's command list and push it to the selected backend.
 * You provide a recorder step via the `record` callback to fill the draw list.
 */
public final class NEWVPFrameRunner {

    private final NEWSBGPUBackend backend;

    public NEWVPFrameRunner(NEWSBGPUBackend backend) {
        this.backend = backend;
    }

    /** width/height are the current drawable size in pixels. */
    public void runFrame(int width, int height, Consumer<NewSBDrawList> record) {
        NewSBDrawList list = new NewSBDrawList();
        list.beginFrame(width, height);
        try {
            record.accept(list);
        } finally {
            list.endFrame();
        }
        backend.submit(list);
        backend.present();
    }
}
