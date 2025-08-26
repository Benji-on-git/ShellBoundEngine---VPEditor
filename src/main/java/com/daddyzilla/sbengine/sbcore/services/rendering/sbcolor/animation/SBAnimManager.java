package com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.animation;

/**
 * Interface defining animation scheduling operations.
 */
public interface SBAnimManager {
    void start();
    void stop();
    boolean isRunning();
}
