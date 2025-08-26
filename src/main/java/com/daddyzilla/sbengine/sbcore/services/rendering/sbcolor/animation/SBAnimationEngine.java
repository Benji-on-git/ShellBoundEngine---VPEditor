package com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.animation;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Global registry and ticker for all animated SBComponents.
 */
public class SBAnimationEngine {

    private static final Set<SBAnimatedSBComponent> activeAnimations = Collections.synchronizedSet(new HashSet<>());
    private static boolean ticking = false;

    /**
     * Registers an animated component for ticking.
     */
    public static void register(SBAnimatedSBComponent animation) {
        if (animation != null) {
            activeAnimations.add(animation);
        }
    }

    /**
     * Unregisters an animated component.
     */
    public static void unregister(SBAnimatedSBComponent animation) {
        if (animation != null) {
            activeAnimations.remove(animation);
        }
    }

    /**
     * Ticks all registered animations.
     */
    public static void tickAll() {
        synchronized (activeAnimations) {
            for (SBAnimatedSBComponent anim : activeAnimations) {
                anim.tick();
            }
        }
    }

    /**
     * Starts the internal animation scheduler.
     */
    public static void startScheduler() {
        if (!ticking) {
            ticking = true;
            SBJavaAnimScheduler.start(); // ✅ no-arg call now matches your static scheduler
        }
    }

    /**
     * Stops the internal scheduler and clears all animations.
     */
    public static void stopScheduler() {
        ticking = false;
        SBJavaAnimScheduler.stop();
        activeAnimations.clear();
    }

    public static boolean isRunning() {
        return ticking;
    }
}
