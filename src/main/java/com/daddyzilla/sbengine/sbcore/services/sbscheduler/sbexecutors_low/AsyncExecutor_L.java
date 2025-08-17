package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low; // adjust package per tier



import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.AsyncExecutor;

/**
 * Executor for asynchronous tasks using a thread pool.
 */
public class AsyncExecutor_L implements AsyncExecutor {

    private final SBTaskScheduler scheduler;

    public AsyncExecutor_L() {
        // Adjust thread pool size per tier
        this.scheduler = new SBTaskScheduler(2);
    }

    /**
     * Run an SBTask asynchronously immediately.
     */
    public SBTaskHandle runAsync(SBTask task) {
        return scheduler.runLater(task, 0);
    }

    /**
     * Run an SBTask asynchronously after delay in milliseconds.
     */
    public SBTaskHandle runAsyncDelayed(SBTask task, long delayMillis) {
        return scheduler.runLater(task, delayMillis);
    }

    /**
     * Run a repeating SBTask asynchronously.
     */
    public SBTaskHandle runAsyncRepeating(SBTask task, long initialDelayMillis, long periodMillis) {
        return scheduler.runRepeating(task, initialDelayMillis, periodMillis);
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
