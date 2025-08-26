package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.ScissorStack;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.platform.windows.SBGPUBackendWindows;

/** Minimal glue so editor code can render via the GPU using SBDrawList. */
public final class GpuViewportRenderer implements Renderer2D {
    private final SBGPUBackendWindows gpu;
    private DrawList dl;
    private ScissorStack ss;
    private int fbW, fbH;

    public GpuViewportRenderer(SBGPUBackendWindows gpu) { this.gpu = gpu; }

    @Override
    public void begin(int framebufferW, int framebufferH) {
        this.fbW = Math.max(1, framebufferW);
        this.fbH = Math.max(1, framebufferH);
        dl = new DrawList();
        dl.beginFrame(fbW, fbH);
        ss = new ScissorStack(dl, fbW, fbH);
    }

    @Override
    public void clear(int argb) {
        dl.add(new DrawList.DrawCommand(0, 0, fbW, fbH, argb));
    }

    @Override
    public void pushClip(int x, int y, int w, int h) { ss.push(x, y, w, h); }

    @Override
    public void popClip() { ss.pop(); }

    @Override
    public void fillRect(int x, int y, int w, int h, int argb) {
        dl.add(new DrawList.DrawCommand(x, y, w, h, argb));
    }

    @Override
    public void blit(RawImage img, int x, int y, int w, int h, int tintARGB) {
        if (img == null) return;
        long hnd = dl.ensureImageHandle(img);
        if (hnd != 0L) dl.add(new DrawList.DrawCommand(hnd, x, y, w, h, tintARGB));
    }

    @Override
    public void end() {
        dl.endFrame();
        gpu.submit(dl);
        gpu.present();
        gpu.pollEvents();
        dl = null; ss = null;
    }

    // Optional helpers if you need them
    public int framebufferWidth()  { return fbW; }
    public int framebufferHeight() { return fbH; }
}
