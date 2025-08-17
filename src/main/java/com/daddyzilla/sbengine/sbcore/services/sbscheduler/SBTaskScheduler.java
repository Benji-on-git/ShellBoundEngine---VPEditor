package com.daddyzilla.sbengine.sbcore.services.sbscheduler;

import java.util.concurrent.*;

/**
 * Pure Java task scheduler with no Bukkit dependencies.
 */
public class SBTaskScheduler {

    private final ScheduledExecutorService executor;

    /**
     * Create a scheduler with a fixed thread pool.
     * @param threadPoolSize number of threads to run tasks
     */
    public SBTaskScheduler(int threadPoolSize) {
        this.executor = Executors.newScheduledThreadPool(threadPoolSize);
    }

    /**
     * Schedule a one-time task after a delay in milliseconds.
     */
    public SBTaskHandle runLater(SBTask task, long delayMillis) {
        Future<?> future = executor.schedule(() -> {
            if (!task.isCancelled()) {
                task.run();
            }
        }, delayMillis, TimeUnit.MILLISECONDS);
        return new SBTaskHandle(future);
    }

    /**
     * Schedule a repeating task with initial delay and period in milliseconds.
     */
    public SBTaskHandle runRepeating(SBTask task, long initialDelayMillis, long periodMillis) {
        ScheduledFuture<?> future = executor.scheduleAtFixedRate(() -> {
            if (!task.isCancelled()) {
                task.run();
            }
        }, initialDelayMillis, periodMillis, TimeUnit.MILLISECONDS);
        return new SBTaskHandle(future);
    }

    /**
     * Shutdown the scheduler, no new tasks will run.
     */
    public void shutdown() {
        executor.shutdown();
    }
}
