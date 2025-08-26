package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge.GpuViewportRenderer;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge.Renderer2D;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge.SoftwareRenderer2D;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUBackend;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUFactory;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.platform.windows.SBGPUBackendWindows;

import org.lwjgl.glfw.GLFW;

public final class GpuViewportSmoke {
    public static void main(String[] args) {
        boolean startCPU = false;
        for (String a : args) if ("--cpu".equalsIgnoreCase(a)) { startCPU = true; break; }

        final GPUBackend backend = GPUFactory.create();
        final SBGPUBackendWindows win = (SBGPUBackendWindows) backend;
        win.init(startCPU ? "Viewport Smoke (CPU fallback)" : "Viewport Smoke (GPU)", 1000, 640);

        final boolean[] useCPU = { startCPU };
        final boolean[] swapRequested = { false };

        GLFW.glfwSetKeyCallback(
            win.getWindow(),
            (wnd, key, sc, action, mods) -> {
                if (action == GLFW.GLFW_PRESS) {
                    if (key == GLFW.GLFW_KEY_ESCAPE) GLFW.glfwSetWindowShouldClose(wnd, true);
                    if (key == GLFW.GLFW_KEY_F10) { useCPU[0] = !useCPU[0]; swapRequested[0] = true; }
                }
            }
        );

        Renderer2D renderer = useCPU[0] ? new SoftwareRenderer2D()
                                        : new GpuViewportRenderer(win);

        RawImage img = new RawImage(128, 128);
        SBGraphics2D g = new SBGraphics2D(img);
        g.setColor(0xFF202020).clearWithCurrent();
        for (int ty = 0; ty < 8; ty++) for (int tx = 0; tx < 8; tx++) {
            boolean on = ((tx + ty) & 1) == 0;
            g.setColor(on ? 0xFF0A84FF : 0xFF34C759).fillRect(tx * 16, ty * 16, 16, 16);
        }

        long start = System.nanoTime();
        while (!win.shouldClose()) {
            if (swapRequested[0]) {
                try { renderer.end(); } catch (Throwable ignore) {}
                renderer = useCPU[0] ? new SoftwareRenderer2D() : new GpuViewportRenderer(win);
                GLFW.glfwSetWindowTitle(win.getWindow(), useCPU[0] ? "Viewport Smoke (CPU fallback)" : "Viewport Smoke (GPU)");
                swapRequested[0] = false;
            }

            int W = win.getFramebufferWidth();
            int H = win.getFramebufferHeight();
            double t = (System.nanoTime() - start) * 1e-9;

            int panelW = Math.max(300, W - 520);
            int panelH = Math.max(220, H - 240);
            int panelX = (W - panelW) / 2;
            int panelY = (H - panelH) / 2;

            renderer.begin(W, H);

            renderer.clear(0xFF101422);

            renderer.fillRect(panelX, panelY, panelW, panelH, 0xCC1C1F29);
            int b = 0x80FFFFFF;
            renderer.fillRect(panelX, panelY, panelW, 1, b);
            renderer.fillRect(panelX, panelY + panelH - 1, panelW, 1, b);
            renderer.fillRect(panelX, panelY, 1, panelH, b);
            renderer.fillRect(panelX + panelW - 1, panelY, 1, panelH, b);

            renderer.pushClip(panelX + 1, panelY + 1, panelW - 2, panelH - 2);

            emitEditorViewport(renderer, panelX, panelY, panelW, panelH, img, t);

            renderer.popClip();

            renderer.fillRect(16, 16, 220, 28, 0x80333333);
            renderer.fillRect(20, 20, 212, 20, 0xFF0A84FF);

            renderer.end();

            if (renderer instanceof SoftwareRenderer2D sw) {
                RawImage frame = sw.getFrameImage();

                // >>> IMPORTANT: mark the CPU framebuffer as dirty so the GPU re-uploads it
                win.invalidateTexture(frame);

                DrawList dl = new DrawList();
                dl.beginFrame(W, H);
                long hnd = dl.ensureImageHandle(frame);
                dl.add(new DrawList.DrawCommand(hnd, 0, 0, W, H, 0xFFFFFFFF));
                dl.endFrame();
                backend.submit(dl);
                backend.present();
            }

            win.pollEvents();
        }

        win.shutdown();
    }

    private static void emitEditorViewport(Renderer2D r,
                                           int panelX, int panelY, int panelW, int panelH,
                                           RawImage img, double t) {
        int innerPad = 10;
        int innerX = panelX + innerPad;
        int innerY = panelY + innerPad;
        int innerW = panelW - innerPad * 2;
        int innerH = panelH - innerPad * 2;

        r.pushClip(innerX, innerY, innerW, innerH);

        int cx = innerX + innerW / 2;
        int cy = innerY + innerH / 2;
        int x = (int) (cx - 64 + Math.sin(t) * (innerW * 0.35));
        int y = (int) (cy - 64 + Math.cos(t * 0.8) * (innerH * 0.25));

        r.fillRect(x - 12, y - 12, 152, 152, 0x40222222);
        r.blitOpaque(img, x, y, 128, 128);
        r.fillRect(innerX - 80, cy - 3, innerW + 160, 6, 0x80FFD60A);

        r.popClip();
    }
}
