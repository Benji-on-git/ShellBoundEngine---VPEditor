package com.daddyzilla.sbengine.sbcore.sbgpu.platform.windows;

import com.daddyzilla.sbengine.sbcore.sbgpu.gpurenderers.SBGPUBackend;
import com.daddyzilla.sbengine.sbcore.sbgpu.gpurenderers.SBTexture;
import com.daddyzilla.sbengine.sbcore.sbgpu.gpurenderers.SBTextureAtlas;
import com.daddyzilla.sbengine.sbcore.sbgpu.gpurenderers.SBSpriteBatcher;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBDrawList;

import java.util.Arrays;

/**
 * Windows-specific GPU backend.
 * For now, uses a software backbuffer + Rig.present() JNI call.
 * Later, you can swap out internals for Direct3D or OpenGL without touching engine code.
 */
public final class SBGPUBackendWindows implements SBGPUBackend {
    private long hwnd;
    private int width;
    private int height;
    private int[] backbuffer;

    private final SBSpriteBatcher batcher = new SBSpriteBatcher();

    public SBGPUBackendWindows() { }

    // ✔ accepts primitive handle (no allocation yet; call initContext later)
    public SBGPUBackendWindows(long nativeWindowHandle) {
        this.hwnd = nativeWindowHandle;
    }

    // ✔ accepts boxed Long (delegates)
    public SBGPUBackendWindows(Long nativeWindowHandle) {
        this(nativeWindowHandle != null ? nativeWindowHandle.longValue() : 0L);
    }

    // (optional) one-shot constructor that fully initializes
    public SBGPUBackendWindows(long nativeWindowHandle, int initialWidth, int initialHeight) {
        this();
        initContext(nativeWindowHandle, initialWidth, initialHeight);
    }

    @Override
    public void initContext(long nativeWindowHandle, int initialWidth, int initialHeight) {
        this.hwnd = nativeWindowHandle;
        this.width = initialWidth;
        this.height = initialHeight;
        this.backbuffer = new int[width * height];
    }

    @Override
    public void resize(int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) return;
        this.width = newWidth;
        this.height = newHeight;
        this.backbuffer = new int[width * height];
    }

    @Override
    public void submit(SBDrawList drawList) {
        java.util.Arrays.fill(backbuffer, 0xFF202020);
        batcher.renderToBuffer(drawList, backbuffer, width, height);
    }

    @Override
    public void present() {
        com.daddyzilla.rig.Rig.present(hwnd, backbuffer, width, height);
    }

    @Override
    public void dispose() {
        backbuffer = null;
    }

    public int[] buffer() { return backbuffer; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
