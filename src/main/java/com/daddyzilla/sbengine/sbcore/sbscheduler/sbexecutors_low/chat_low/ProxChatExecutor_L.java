package com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_low.chat_low;

import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskScheduler;

/**
 * Proximity Chat Executor for Low Spec servers.
 */
public class ProxChatExecutor_L {

    private final SBTaskScheduler scheduler;

    public ProxChatExecutor_L() {
        // Smaller thread pool for low spec chat
        this.scheduler = new SBTaskScheduler(1);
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
