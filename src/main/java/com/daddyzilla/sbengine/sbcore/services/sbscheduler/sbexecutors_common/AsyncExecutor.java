package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;

/**
 * Interface for asynchronous executor.
 * Handles scheduling of tasks in background threads.
 */
public interface AsyncExecutor {

    /**
     * Run a task asynchronously immediately.
     */
    SBTaskHandle runAsync(SBTask task);

    /**
     * Run a task asynchronously after a delay in milliseconds.
     */
    SBTaskHandle runAsyncDelayed(SBTask task, long delayMillis);

    /**
     * Run a repeating task asynchronously.
     */
    SBTaskHandle runAsyncRepeating(SBTask task, long initialDelayMillis, long periodMillis);

    /**
     * Shutdown this executor and free resources.
     */
    void shutdown();
}
