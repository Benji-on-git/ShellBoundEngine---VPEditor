package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;

/**
 * Interface for main thread executor.
 * Responsible for running tasks on the main thread.
 */
public interface MainThreadExecutor {

    /**
     * Schedule a Runnable task on the main thread.
     */
    void execute(Runnable task);

    /**
     * Schedule an SBTask on the main thread.
     */
    void executeSBTask(SBTask task);

    /**
     * Execute all pending tasks queued for the main thread.
     * Typically called once per main loop tick.
     */
    void executePendingTasks();
}
