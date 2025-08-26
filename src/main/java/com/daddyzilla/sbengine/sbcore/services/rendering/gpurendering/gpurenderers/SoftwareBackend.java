package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;

/**
 * Headless software fallback.
 * - No Swing/AWT, no native windowing.
 * - Runs a fixed-timestep loop (60 Hz) and logs FPS once per second.
 * - Exits cleanly on Ctrl+C (SIGINT) or when the thread is interrupted.
 */
public final class SoftwareBackend implements GPUBackend {

    private volatile boolean running = false;
    private DrawList lastFrame;

    @Override
    public void run() {
        running = true;
        long frameDuration = 1_000_000_000L / 60; // 60 Hz
        long lastLog = System.nanoTime();
        int frames = 0;

        while (running && !Thread.currentThread().isInterrupted()) {
            long start = System.nanoTime();

            // --- simulate presenting the last submitted frame ---
            present();

            frames++;
            if (System.nanoTime() - lastLog >= 1_000_000_000L) {
                System.out.println("[SBSoftwareBackend] FPS = " + frames);
                frames = 0;
                lastLog = System.nanoTime();
            }

            // --- simple fixed timestep sleep ---
            long elapsed = System.nanoTime() - start;
            long sleepNanos = frameDuration - elapsed;
            if (sleepNanos > 0) {
                try {
                    Thread.sleep(sleepNanos / 1_000_000L, (int) (sleepNanos % 1_000_000L));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    @Override
    public void submit(DrawList list) {
        // Just store it — no real rendering in software fallback
        this.lastFrame = list;
    }

    @Override
    public void present() {
        if (lastFrame != null) {
            // Instead of rendering, just log what would be drawn
            System.out.println("[SBSoftwareBackend] Presenting frame with " +
                               lastFrame.commandCount() + " commands (" +
                               lastFrame.getFrameWidth() + "x" +
                               lastFrame.getFrameHeight() + ")");
        } else {
            System.out.println("[SBSoftwareBackend] Presenting empty frame");
        }
    }

    @Override
    public void close() {
        running = false;
        System.out.println("[SBSoftwareBackend] Shutting down cleanly.");
    }
}
