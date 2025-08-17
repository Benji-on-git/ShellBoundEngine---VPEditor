package com.daddyzilla.sbengine.sbcore.services.sbgpu.gpurenderers;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawList;

/**
 * Rendering Hardware Interface (RHI).
 * Implementations: software (replay), native GPU (Windows), etc.
 */
public interface SBGPUBackend {
    void initContext(long windowHandle, int width, int height);
    void resize(int width, int height);
    void submit(SBDrawList list);
    void present();
    void dispose();
}
