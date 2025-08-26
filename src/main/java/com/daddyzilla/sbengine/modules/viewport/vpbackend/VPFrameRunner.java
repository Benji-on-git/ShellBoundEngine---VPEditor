package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import java.util.function.Consumer;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUBackend;

/**
 * Small helper to build a frame's command list and push it to the selected backend.
 * You provide a recorder step via the `record` callback to fill the draw list.
 */
public final class VPFrameRunner {

    private final GPUBackend backend;

    public VPFrameRunner(GPUBackend backend) {
        this.backend = backend;
    }

    /** width/height are the current drawable size in pixels. */
    public void runFrame(int width, int height, Consumer<DrawList> record) {
        DrawList list = new DrawList();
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
