package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.chat_low;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.BackgroundExecutor;

/**
 * Background Executor for Chat on Low Spec servers.
 */
public class BackgroundExecutor_LCH implements BackgroundExecutor {

    private final SBTaskScheduler scheduler;

    public BackgroundExecutor_LCH() {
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
