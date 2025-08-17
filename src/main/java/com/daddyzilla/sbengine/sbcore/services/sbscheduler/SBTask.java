package com.daddyzilla.sbengine.sbcore.services.sbscheduler;

/**
 * Abstract base class for scheduled tasks.
 * Extend and implement run() with your task logic.
 */
public abstract class SBTask {

    private volatile boolean cancelled = false;

    /**
     * Task logic to be executed.
     */
    public abstract void run();

    /**
     * Cancel this task.
     */
    public final void cancel() {
        cancelled = true;
        onCancel();
    }

    /**
     * Check if this task has been cancelled.
     */
    public boolean isCancelled() {
        return cancelled;
    }

    /**
     * Called once after cancellation.
     * Override for cleanup if needed.
     */
    protected void onCancel() {}
}
