package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskScheduler;

/**
 * SBHWController — hardware rendering orchestrator (stubbed for now).
 * Can optionally run its own render loop using SBTaskScheduler.
 */
public class SBHWController {

    private volatile boolean initialized = false;
    private volatile boolean vsyncEnabled = true;
    private volatile int viewportWidth = 0;
    private volatile int viewportHeight = 0;

    // Optional internal loop
    private SBTaskScheduler scheduler;     // inject if you want internal loop
    private SBTaskHandle renderLoopHandle; // repeating task handle
    private int targetFps = 60;

    public SBHWController() {}

    /** Optionally provide a scheduler so this controller can run its own loop. */
    public SBHWController withScheduler(SBTaskScheduler scheduler) {
        this.scheduler = scheduler;
        return this;
    }

    // ---- Lifecycle ----
    public void init() {
        if (initialized) return;
        // TODO: create GPU context / swapchain
        initialized = true;
        log("[SBHWController] Initialized (stub).");
    }

    public void resize(int width, int height) {
        this.viewportWidth = Math.max(0, width);
        this.viewportHeight = Math.max(0, height);
        if (!initialized) return;
        // TODO: glViewport / swapchain resize
        log("[SBHWController] Resized to " + viewportWidth + "x" + viewportHeight);
    }

    public void render(CoreCameraImpl scene, CoreCameraContract camera) {
        if (!initialized) { warn("[SBHWController] render() before init()."); return; }
        if (scene == null || camera == null) return;
        // TODO: issue GPU draw calls from SceneGraph using camera
    }

    public void present(SBRawImage frame) {
        if (!initialized) { warn("[SBHWController] present() before init()."); return; }
        if (frame == null) return;
        // TODO: upload frame to texture, draw fullscreen quad, swap buffers
    }

    public void setVSync(boolean enabled) {
        this.vsyncEnabled = enabled;
        if (!initialized) return;
        // TODO: apply swap interval
        log("[SBHWController] VSync " + (enabled ? "enabled" : "disabled"));
    }

    public void dispose() {
        stopRenderLoop();
        if (!initialized) return;
        // TODO: destroy GPU resources/context
        initialized = false;
        log("[SBHWController] Disposed (stub).");
    }

    // ---- Optional render loop orchestration ----
    public void startRenderLoop(int fps, Runnable onFrame) {
        if (scheduler == null) { warn("[SBHWController] No scheduler set. Call withScheduler()."); return; }
        if (renderLoopHandle != null) { stopRenderLoop(); }

        this.targetFps = Math.max(1, fps);
        long periodMs = Math.max(1, 1000 / this.targetFps);

        SBTask task = new LoopTask(() -> {
            if (!initialized) return;
            try { onFrame.run(); } catch (Throwable t) { t.printStackTrace(); }
        });

        renderLoopHandle = scheduler.runRepeating(task, 0, periodMs);
        log("[SBHWController] Render loop started at " + this.targetFps + " FPS.");
    }

    public void stopRenderLoop() {
        if (renderLoopHandle != null) {
            try { renderLoopHandle.cancel(); } catch (Throwable ignored) {}
            renderLoopHandle = null;
            log("[SBHWController] Render loop stopped.");
        }
    }

    // ---- Introspection ----
    public boolean isInitialized() { return initialized; }
    public boolean isVSyncEnabled() { return vsyncEnabled; }
    public int getViewportWidth() { return viewportWidth; }
    public int getViewportHeight() { return viewportHeight; }
    public int getTargetFps() { return targetFps; }

    // ---- Logging helpers ----
    private static void log(String s)  { System.out.println(s); }
    private static void warn(String s) { System.err.println(s); }

    // ---- Helper: SBTask wrapper that runs a Runnable and respects cancellation ----
    private static final class LoopTask extends SBTask {
        private final Runnable r;
        LoopTask(Runnable r) { this.r = r; }
        @Override public void run() {
            if (isCancelled()) return;
            r.run();
        }
        // onCancel() inherited; no extra cleanup needed here
    }
}
