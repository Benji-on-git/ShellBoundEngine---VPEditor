package com.daddyzilla.sbengine.sbcore.services.sbscheduler;

import java.util.concurrent.Future;

/**
 * Handle to manage a scheduled task.
 */
public class SBTaskHandle {

    private final Future<?> future;

    public SBTaskHandle(Future<?> future) {
        this.future = future;
    }

    /**
     * Cancel the scheduled task.
     */
    public void cancel() {
        future.cancel(false);
    }

    /**
     * Check if the task is cancelled.
     */
    public boolean isCancelled() {
        return future.isCancelled();
    }
}
