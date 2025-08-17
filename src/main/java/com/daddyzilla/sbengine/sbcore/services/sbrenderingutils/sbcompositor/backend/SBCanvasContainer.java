package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend;

/**
 * Abstract canvas container for SBEngine rendering backends.
 * This class replaces JPanel as a rendering surface.
 */
public abstract class SBCanvasContainer {

    protected int width;
    protected int height;
    protected boolean running;

    /**
     * Initializes the canvas container with initial size.
     */
    public SBCanvasContainer(int width, int height) {
        this.width = width;
        this.height = height;
        this.running = false;
    }

    /** Starts the canvas lifecycle (rendering + updates) */
    public final void startLoop() {
        if (!running) {
            running = true;
            onStart();
            mainLoop();
        }
    }

    /** Stops the rendering loop */
    public final void stopLoop() {
        running = false;
        onStop();
    }

    /** The main rendering loop (can be overridden for custom control) */
    protected void mainLoop() {
        // Simple non-threaded loop (you can replace this with timer-driven or engine tick later)
        new Thread(() -> {
            while (running) {
                long start = System.nanoTime();

                render();
                onPostRender();

                long frameTime = System.nanoTime() - start;
                long sleepTime = Math.max(0, (16_666_667 - frameTime) / 1_000_000); // ~60fps
                try {
                    Thread.sleep(sleepTime);
                } catch (InterruptedException ignored) {}
            }
        }, "SBRenderLoop").start();
    }

    /** Called once when loop starts */
    protected void onStart() {}

    /** Called once when loop stops */
    protected void onStop() {}

    /** Called after every render frame */
    protected void onPostRender() {}

    /** Resize the canvas */
    public void updateSize(int width, int height) {
        this.width = width;
        this.height = height;
        onResize(width, height);
    }

    /** Hook for subclasses to respond to resize */
    protected void onResize(int width, int height) {}

    /** Must be implemented by backends to render one frame */
    public abstract void render();

    /** Canvas width */
    public int getWidth() {
        return width;
    }

    /** Canvas height */
    public int getHeight() {
        return height;
    }

    /** Is the rendering loop running? */
    public boolean isRunning() {
        return running;
    }
}
