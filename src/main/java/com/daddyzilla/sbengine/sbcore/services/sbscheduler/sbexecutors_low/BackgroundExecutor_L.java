package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low; // adjust package per tier

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.BackgroundExecutor;

/**
 * Executor for lightweight background tasks.
 */
public class BackgroundExecutor_L implements BackgroundExecutor {

    private final SBTaskScheduler scheduler;

    public BackgroundExecutor_L() {
        // Smaller thread pool than AsyncExecutor
        this.scheduler = new SBTaskScheduler(1);
    }

    public SBTaskHandle runBackground(SBTask task) {
        return scheduler.runLater(task, 0);
    }

    public SBTaskHandle runBackgroundDelayed(SBTask task, long delayMillis) {
        return scheduler.runLater(task, delayMillis);
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
