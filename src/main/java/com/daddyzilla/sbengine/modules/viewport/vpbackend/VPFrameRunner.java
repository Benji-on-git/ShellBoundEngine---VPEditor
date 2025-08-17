package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import java.util.function.Consumer;

import com.daddyzilla.sbengine.sbcore.services.sbgpu.gpurenderers.SBGPUBackend;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawList;

/**
 * Small helper to build a frame's command list and push it to the selected backend.
 * You provide a recorder step via the `record` callback to fill the draw list.
 */
public final class VPFrameRunner {

    private final SBGPUBackend backend;

    public VPFrameRunner(SBGPUBackend backend) {
        this.backend = backend;
    }

    /** width/height are the current drawable size in pixels. */
    public void runFrame(int width, int height, Consumer<SBDrawList> record) {
        SBDrawList list = new SBDrawList();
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
