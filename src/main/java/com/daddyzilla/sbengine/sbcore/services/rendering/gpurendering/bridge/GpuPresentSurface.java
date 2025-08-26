package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUBackend;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUFactory;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.platform.windows.SBGPUBackendWindows;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbcompositor.backend.SBCanvasSurface;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

/**
 * GPU window that satisfies SBCanvasSurface and provides simple
 * input hooks for editor integration.
 */
public final class GpuPresentSurface implements SBCanvasSurface {
    // ---------- Input types & buttons ----------
    public static final int KEY_PRESS = 1, KEY_RELEASE = 2;

    public static final int MOUSE_MOVE = 10, MOUSE_DRAG = 11,
                            MOUSE_DOWN = 12, MOUSE_UP   = 13,
                            MOUSE_WHEEL= 14;

    public static final int BUTTON_LEFT = 0, BUTTON_RIGHT = 1, BUTTON_MIDDLE = 2;

    @FunctionalInterface public interface KeyHandler {
        void onKey(int type, int keycode, int mods);
    }
    @FunctionalInterface public interface MouseHandler {
        void onMouse(int type, int x, int y, int button, int wheelDelta, int mods, long timeNanos);
    }

    // ---------- Backend / window ----------
    private GPUBackend backend;
    private SBGPUBackendWindows win;
    private long windowHandle = 0L;

    // ---------- Surface state ----------
    private int logicalW = 1, logicalH = 1;
    private int bgARGB = 0xFF000000;
    private double scaleX = 1.0, scaleY = 1.0;
    private CoreCameraContract camera;

    // ---------- Callbacks ----------
    private Consumer<SBCanvasSurface> onResize;
    private KeyHandler   keyHandler;
    private MouseHandler mouseHandler;

    // track last mouse pos to emit for wheel/up if needed
    private int lastMouseX = 0, lastMouseY = 0;

    // ---------- Ctors ----------
    public GpuPresentSurface() {}

    public GpuPresentSurface(String title, int width, int height) {
        open(width, height, title);
    }

    // =========================================================
    // ===============  SBCanvasSurface contract  ==============
    // =========================================================

    @Override
    public void open(int width, int height, String title) {
        if (backend != null) return;
        backend = GPUFactory.create();
        win = (SBGPUBackendWindows) backend;
        win.init(title != null ? title : "GPU Surface", width, height);
        windowHandle = win.getWindow();

        // initial sizes
        logicalW = Math.max(1, win.getFramebufferWidth());
        logicalH = Math.max(1, win.getFramebufferHeight());
        scaleX = 1.0;
        scaleY = 1.0;

        // ---- GLFW callbacks forwarding ----
        GLFW.glfwSetKeyCallback(windowHandle, (wnd, key, sc, action, mods) -> {
            if (keyHandler == null) return;
            if (action == GLFW.GLFW_PRESS)   keyHandler.onKey(KEY_PRESS,   key, mods);
            if (action == GLFW.GLFW_RELEASE) keyHandler.onKey(KEY_RELEASE, key, mods);
        });

        GLFW.glfwSetCursorPosCallback(windowHandle, (wnd, xpos, ypos) -> {
            lastMouseX = (int) xpos; lastMouseY = (int) ypos;
            if (mouseHandler != null) {
                mouseHandler.onMouse(MOUSE_MOVE, lastMouseX, lastMouseY, -1, 0, 0, System.nanoTime());
            }
        });

        GLFW.glfwSetMouseButtonCallback(windowHandle, (wnd, button, action, mods) -> {
            if (mouseHandler == null) return;
            int b = switch (button) {
                case GLFW.GLFW_MOUSE_BUTTON_LEFT   -> BUTTON_LEFT;
                case GLFW.GLFW_MOUSE_BUTTON_RIGHT  -> BUTTON_RIGHT;
                case GLFW.GLFW_MOUSE_BUTTON_MIDDLE -> BUTTON_MIDDLE;
                default -> BUTTON_LEFT;
            };
            if (action == GLFW.GLFW_PRESS) {
                mouseHandler.onMouse(MOUSE_DOWN, lastMouseX, lastMouseY, b, 0, mods, System.nanoTime());
            } else if (action == GLFW.GLFW_RELEASE) {
                mouseHandler.onMouse(MOUSE_UP,   lastMouseX, lastMouseY, b, 0, mods, System.nanoTime());
            }
        });

        GLFW.glfwSetScrollCallback(windowHandle, (wnd, dx, dy) -> {
            if (mouseHandler != null) {
                int wheelDelta = (int) Math.round(dy * 120.0); // keep same unit used by editor
                mouseHandler.onMouse(MOUSE_WHEEL, lastMouseX, lastMouseY, -1, wheelDelta, 0, System.nanoTime());
            }
        });

        GLFW.glfwSetWindowSizeCallback(windowHandle, (wnd, w, h) -> {
            logicalW = Math.max(1, w);
            logicalH = Math.max(1, h);
            if (onResize != null) onResize.accept(this);
        });
    }

    @Override
    public void close() {
        if (win != null) {
            win.shutdown();
            win = null;
        }
        backend = null;
        windowHandle = 0L;
    }

    @Override
    public void setBackgroundARGB(int argb) {
        this.bgARGB = argb;
    }

    public void setCamera(CoreCameraContract cam) {
        this.camera = cam; // stored for pipelines that query surface camera
    }

    @Override
    public void onResize(Consumer<SBCanvasSurface> cb) {
        this.onResize = cb;
    }

    @Override
    public int getLogicalWidth() { return logicalW; }

    @Override
    public int getLogicalHeight() { return logicalH; }

    @Override
    public int getDeviceScaleX() { return (int) Math.max(1, Math.round(scaleX)); }

    @Override
    public int getDeviceScaleY() { return (int) Math.max(1, Math.round(scaleY)); }

    @Override
    public void present(RawImage frame) {
        if (backend == null || frame == null) return;

        // Blit the CPU frame to the GPU window using a textured drawlist.
        DrawList dl = new DrawList();
        dl.beginFrame(logicalW, logicalH);
        long hnd = dl.ensureImageHandle(frame);
        // Full-window blit with opaque tint
        dl.add(new DrawList.DrawCommand(hnd, 0, 0, logicalW, logicalH, 0xFFFFFFFF));
        dl.endFrame();

        backend.submit(dl);
        backend.present();

        // Also poll here so callers can just call present() each frame if they want.
        pollEvents();
    }

    // =========================================================
    // ===============  Convenience (window ops) ===============
    // =========================================================

    /** Optional helper used by VPManager. */
    public void maximize() {
        if (windowHandle != 0L) GLFW.glfwMaximizeWindow(windowHandle);
    }

    /** Optional helper used by VPManager. */
    public void requestFocus() {
        if (windowHandle != 0L) GLFW.glfwFocusWindow(windowHandle);
    }

    /** Optional helper used by VPManager. */
    public void setDecorated(boolean decorated) {
        if (windowHandle != 0L) {
            GLFW.glfwSetWindowAttrib(windowHandle, GLFW.GLFW_DECORATED, decorated ? GLFW.GLFW_TRUE : GLFW.GLFW_FALSE);
        }
    }

    /** Pump OS events. */
    public void pollEvents() {
        if (win != null) win.pollEvents();
    }

    /** Query close flag. */
    public boolean shouldClose() {
        return (win != null) && win.shouldClose();
    }

    // =========================================================
    // =====================  Input hooks  =====================
    // =========================================================

    public void setKeyHandler(KeyHandler h)   { this.keyHandler = h; }
    public void setMouseHandler(MouseHandler h){ this.mouseHandler = h; }

    // =========================================================
    // ===============  Minimal getters used elsewhere =========
    // =========================================================
    public long getWindowHandle() { return windowHandle; }
    public int  getBackgroundARGB(){ return bgARGB; }
    public CoreCameraContract getCamera() { return camera; }
}
