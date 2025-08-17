package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.chat_medium;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskScheduler;

/**
 * Proximity Chat Executor for Medium Spec servers.
 */
public class ProxChatExecutor_M {

    private final SBTaskScheduler scheduler;

    public ProxChatExecutor_M() {
        // Medium sized thread pool for chat tasks
        this.scheduler = new SBTaskScheduler(3);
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
