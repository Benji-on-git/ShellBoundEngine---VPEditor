package com.daddyzilla.sbengine.sbcore.NEWsbgpu;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NewSBDrawList;

/**
 * Rendering Hardware Interface (RHI).
 * Implementations: software (replay), native GPU (Windows), etc.
 */
public interface NEWSBGPUBackend {
    void initContext(long windowHandle, int width, int height);
    void resize(int width, int height);
    void submit(NewSBDrawList list);
    void present();
    void dispose();
}
