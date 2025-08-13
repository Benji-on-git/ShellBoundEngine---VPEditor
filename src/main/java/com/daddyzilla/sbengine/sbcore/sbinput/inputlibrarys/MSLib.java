package com.daddyzilla.sbengine.sbcore.sbinput.inputlibrarys;

import java.util.HashSet;
import java.util.Set;

/**
 * MSLib — internal mouse state machine.
 * Tracks buttons, wheel, relative motion, and absolute position.
 *
 * Buttons: "ms.LMB", "ms.MMB", "ms.RMB"
 * Axes   : "ms.Wheel", "ms.MoveX", "ms.MoveY"
 * Values : "ms.PosX", "ms.PosY"
 */
public final class MSLib {

    // --- Buttons (held + edge states this frame)
    private final Set<String> down = new HashSet<>();
    private final Set<String> pressed = new HashSet<>();
    private final Set<String> released = new HashSet<>();

    // --- Per-frame accumulators (reset each beginFrame)
    private float wheelAccum = 0f;
    private float moveXAccum = 0f;
    private float moveYAccum = 0f;

    // --- Absolute position (if provided by adapter)
    private float mouseX = 0f;
    private float mouseY = 0f;
    private boolean mousePosKnown = false;

    /** Clear edge flags and accumulators at frame start. */
    public void beginFrame() {
        pressed.clear();
        released.clear();
        wheelAccum = 0f;
        moveXAccum = 0f;
        moveYAccum = 0f;
        // Keep absolute pos as-is between frames
    }

    /** Reserved for transitions (noop). */
    public void endFrame() {
        // no-op
    }

    /** Button down: accepts "ms.LMB", "ms.MMB", "ms.RMB". */
    public void down(String msButton) {
        if (msButton == null || !msButton.startsWith("ms.")) return;
        if (down.add(msButton)) {
            pressed.add(msButton);
        }
    }

    /** Button up. */
    public void up(String msButton) {
        if (msButton == null || !msButton.startsWith("ms.")) return;
        if (down.remove(msButton)) {
            released.add(msButton);
        }
    }

    /** Wheel delta for this frame (positive = up, negative = down). */
    public void wheel(float amount) {
        wheelAccum += amount;
    }

    /** Relative motion (dx, dy). */
    public void move(float dx, float dy) {
        moveXAccum += dx;
        moveYAccum += dy;
    }

    /** Absolute motion to (x,y) with deltas. */
    public void moveTo(float x, float y, float dx, float dy) {
        move(dx, dy);
        mouseX = x;
        mouseY = y;
        mousePosKnown = true;
    }

    // -------- Queries (buttons) --------
    public boolean isDown(String msButton) {
        return msButton != null && down.contains(msButton);
    }

    public boolean justPressed(String msButton) {
        return msButton != null && pressed.contains(msButton);
    }

    public boolean justReleased(String msButton) {
        return msButton != null && released.contains(msButton);
    }

    // -------- Queries (axes / values) --------
    public float axis(String code) {
        if (code == null) return 0f;
        switch (code) {
            case "ms.Wheel": return wheelAccum;
            case "ms.MoveX": return moveXAccum;
            case "ms.MoveY": return moveYAccum;
            default: return 0f;
        }
    }

    public float value(String code) {
        if (code == null) return 0f;
        switch (code) {
            case "ms.PosX": return mousePosKnown ? mouseX : Float.NaN;
            case "ms.PosY": return mousePosKnown ? mouseY : Float.NaN;
            default: return 0f;
        }
    }
}
