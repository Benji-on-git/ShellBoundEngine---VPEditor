package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low;

import java.util.concurrent.ConcurrentLinkedQueue;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.MainThreadExecutor;

/**
 * Executor for running tasks on the main thread.
 * Tasks are queued and expected to be processed
 * by the main loop calling `executePendingTasks()`.
 */
public class MainThreadExecutor_L implements MainThreadExecutor {  // <-- Added 'implements MainThreadExecutor' here

    private final ConcurrentLinkedQueue<Runnable> taskQueue = new ConcurrentLinkedQueue<>();

    /**
     * Schedule a Runnable task on the main thread.
     * This method overrides the interface method.
     */
    @Override  // <-- Added override annotation
    public void execute(Runnable task) {
        taskQueue.offer(task);
    }

    /**
     * Execute all pending tasks queued for the main thread.
     * Typically called once per main loop tick.
     * Overrides the interface method.
     */
    @Override  // <-- Added override annotation
    public void executePendingTasks() {
        Runnable task;
        while ((task = taskQueue.poll()) != null) {
            try {
                task.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Schedule an SBTask on the main thread.
     * Overrides the interface method.
     */
    @Override  // <-- Added override annotation
    public void executeSBTask(SBTask sbTask) {
        execute(() -> {
            if (!sbTask.isCancelled()) {
                sbTask.run();
            }
        });
    }
}
