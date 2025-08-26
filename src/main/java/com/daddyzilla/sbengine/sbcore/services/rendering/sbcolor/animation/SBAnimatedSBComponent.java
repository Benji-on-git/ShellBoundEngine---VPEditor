package com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.animation;

import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.rendering.sbtext.textstylers.TextElement;

/**
 * Represents a text animation consisting of a series of SBComponents.
 * Each frame can be rendered one at a time or cycled through by an animation engine.
 */
public class SBAnimatedSBComponent {

    private final List<TextElement> frames;
    private final int frameDelay; // in ticks (20 ticks = 1 sec)
    private int currentFrame;
    private long lastUpdate;

    public SBAnimatedSBComponent(List<TextElement> frames, int frameDelayTicks) {
        this.frames = frames;
        this.frameDelay = frameDelayTicks;
        this.currentFrame = 0;
        this.lastUpdate = System.currentTimeMillis();
    }

    /**
     * Advances to the next frame if delay has passed.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        long delayMs = frameDelay * 50L; // Convert ticks to ms
        if (now - lastUpdate >= delayMs) {
            currentFrame = (currentFrame + 1) % frames.size();
            lastUpdate = now;
        }
    }

    /**
     * Returns the current SBComponent frame.
     */
    public TextElement getCurrentFrame() {
        return frames.get(currentFrame);
    }

    /**
     * Gets total number of frames.
     */
    public int getFrameCount() {
        return frames.size();
    }

    /**
     * Gets the current frame index.
     */
    public int getCurrentFrameIndex() {
        return currentFrame;
    }

    /**
     * Manually reset the animation to start.
     */
    public void reset() {
        this.currentFrame = 0;
        this.lastUpdate = System.currentTimeMillis();
    }
}
