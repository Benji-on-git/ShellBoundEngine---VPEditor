package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium;

import java.util.concurrent.ConcurrentLinkedQueue;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.MainThreadExecutor;

/**
 * Main thread executor implementation for medium tier.
 */
public class MainThreadExecutor_M implements MainThreadExecutor {

    private final ConcurrentLinkedQueue<Runnable> taskQueue = new ConcurrentLinkedQueue<>();

    @Override
    public void execute(Runnable task) {
        taskQueue.offer(task);
    }

    @Override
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

    @Override
    public void executeSBTask(SBTask sbTask) {
        execute(() -> {
            if (!sbTask.isCancelled()) {
                sbTask.run();
            }
        });
    }
}
