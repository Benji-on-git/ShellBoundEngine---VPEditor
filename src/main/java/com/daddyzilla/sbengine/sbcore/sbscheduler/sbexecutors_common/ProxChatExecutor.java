package com.daddyzilla.sbengine.sbcore.sbscheduler.sbexecutors_common;

import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.sbscheduler.SBTaskHandle;

/**
 * Interface for Proximity Chat Executors.
 */
public interface ProxChatExecutor {
    SBTaskHandle runChatTask(SBTask task);
    SBTaskHandle runChatTaskDelayed(SBTask task, long delayMillis);
    void shutdown();
}
