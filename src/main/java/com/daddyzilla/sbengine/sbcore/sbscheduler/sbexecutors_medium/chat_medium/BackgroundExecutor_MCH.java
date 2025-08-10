package com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_medium.chat_medium;

import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_common.BackgroundExecutor;

/**
 * Background Executor for Chat on Medium Spec servers.
 */
public class BackgroundExecutor_MCH implements BackgroundExecutor {

    private final SBTaskScheduler scheduler;

    public BackgroundExecutor_MCH() {
        this.scheduler = new SBTaskScheduler(2);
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
