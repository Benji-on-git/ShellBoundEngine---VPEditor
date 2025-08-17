package com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.chat_low;

import java.util.concurrent.ConcurrentLinkedQueue;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.SBTask;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.MainThreadExecutor;

/**
 * Main Thread Executor for Chat on Low Spec servers.
 */
public class MainThreadExecutor_LCH implements MainThreadExecutor{

    private final ConcurrentLinkedQueue<Runnable> taskQueue = new ConcurrentLinkedQueue<>();

    public void execute(Runnable task) {
        taskQueue.offer(task);
    }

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

    public void executeSBTask(SBTask sbTask) {
        execute(() -> {
            if (!sbTask.isCancelled()) {
                sbTask.run();
            }
        });
    }
}
