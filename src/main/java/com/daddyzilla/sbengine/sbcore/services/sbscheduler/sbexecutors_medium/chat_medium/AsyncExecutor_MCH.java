package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.chat_medium;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.AsyncExecutor;

/**
 * Async Executor for Chat on Medium Spec servers.
 */
public class AsyncExecutor_MCH implements AsyncExecutor {

    private final SBTaskScheduler scheduler;

    public AsyncExecutor_MCH() {
        this.scheduler = new SBTaskScheduler(4);
    }

    public SBTaskHandle runAsync(SBTask task) {
        return scheduler.runLater(task, 0);
    }

    public SBTaskHandle runAsyncDelayed(SBTask task, long delayMillis) {
        return scheduler.runLater(task, delayMillis);
    }

    public SBTaskHandle runAsyncRepeating(SBTask task, long initialDelayMillis, long periodMillis) {
        return scheduler.runRepeating(task, initialDelayMillis, periodMillis);
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
