package com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.animation;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Pure Java scheduler implementation for SBAnimationEngine.
 * Uses ScheduledExecutorService to tick animations at fixed intervals.
 */
public class SBJavaAnimScheduler {

    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private static boolean running = false;

    public static void start() {
        if (running) return;
        running = true;

        scheduler.scheduleAtFixedRate(() -> {
            try {
                SBAnimationEngine.tickAll();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 50, TimeUnit.MILLISECONDS);
    }

    public static void stop() {
        if (!running) return;
        running = false;
        scheduler.shutdownNow();
    }

    public static boolean isRunning() {
        return running;
    }
}
