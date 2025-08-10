package com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_high.chat_high;

import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_common.BackgroundExecutor;


/**
 * Background Executor for Chat on High Spec servers.
 */
public class BackgroundExecutor_HCH implements BackgroundExecutor{

    private final SBTaskScheduler scheduler;

    public BackgroundExecutor_HCH() {
        this.scheduler = new SBTaskScheduler(4);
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
