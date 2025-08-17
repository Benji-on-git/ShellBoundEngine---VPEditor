package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_high.chat_high;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskScheduler;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.ProxChatExecutor;

/**
 * Proximity Chat Executor for High Spec servers.
 */
public class ProxChatExecutor_H  implements ProxChatExecutor {

    private final SBTaskScheduler scheduler;

    public ProxChatExecutor_H() {
        // Larger thread pool for high spec chat tasks
        this.scheduler = new SBTaskScheduler(6);
    }

    public SBTaskHandle runChatTask(SBTask task) {
        return scheduler.runLater(task, 0);
    }

    public SBTaskHandle runChatTaskDelayed(SBTask task, long delayMillis) {
        return scheduler.runLater(task, delayMillis);
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
