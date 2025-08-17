package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTaskHandle;

/**
 * Interface for background executor.
 * Suitable for lightweight or low-priority background tasks.
 */
public interface BackgroundExecutor {

    /**
     * Run a task in the background immediately.
     */
    SBTaskHandle runBackground(SBTask task);

    /**
     * Run a task in the background after a delay in milliseconds.
     */
    SBTaskHandle runBackgroundDelayed(SBTask task, long delayMillis);

    /**
     * Shutdown this executor and free resources.
     */
    void shutdown();
}
