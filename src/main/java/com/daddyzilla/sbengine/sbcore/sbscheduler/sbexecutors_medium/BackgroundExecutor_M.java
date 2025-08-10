package com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_medium;

import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_common.BackgroundExecutor;

public class BackgroundExecutor_M implements BackgroundExecutor {

    private final SBTaskScheduler scheduler;

    public BackgroundExecutor_M() {
        // Medium spec: medium thread pool for background tasks
        this.scheduler = new SBTaskScheduler(3);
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
