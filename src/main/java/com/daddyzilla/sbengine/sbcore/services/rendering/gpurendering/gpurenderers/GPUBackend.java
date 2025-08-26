package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;

public interface GPUBackend extends AutoCloseable {

    /** Runs the backend’s main loop (if it owns one). */
    void run();

    /** Accept a completed draw list for this frame. */
    void submit(DrawList list);

    /** Display the submitted frame (swap buffers, flush, etc). */
    void present();

    @Override
    default void close() {
        // optional cleanup; backends can override
    }
}
