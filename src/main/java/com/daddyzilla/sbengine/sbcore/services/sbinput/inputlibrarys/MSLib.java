package com.daddyzilla.sbengine.sbcore.services.sbinput.inputlibrarys;

import java.util.HashSet;
import java.util.Set;

/**
 * MSLib — internal mouse state machine.
 * Tracks buttons, wheel, relative motion, and absolute position.
 *
 * Buttons: use MSLib.BTN_LMB / BTN_MMB / BTN_RMB
 * Axes   : use MSLib.AXIS_WHEEL / AXIS_MOVE_X / AXIS_MOVE_Y
 * Values : use MSLib.VAL_POS_X / VAL_POS_Y
 */
public final class MSLib {

    // ===== Public constants (single source of truth for codes) =====
    public static final String BTN_LMB = "ms.LMB";
    public static final String BTN_MMB = "ms.MMB";
    public static final String BTN_RMB = "ms.RMB";

    public static final String AXIS_WHEEL = "ms.Wheel";
    public static final String AXIS_MOVE_X = "ms.MoveX";
    public static final String AXIS_MOVE_Y = "ms.MoveY";

    public static final String VAL_POS_X = "ms.PosX";
    public static final String VAL_POS_Y = "ms.PosY";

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
    private boolean havePrevAbs = false;
    private float prevAbsX = 0f;
    private float prevAbsY = 0f;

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

    /** Button down: accepts BTN_LMB / BTN_MMB / BTN_RMB. */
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

    /** Absolute motion to (x,y) with provided deltas. */
    public void moveTo(float x, float y, float dx, float dy) {
        move(dx, dy);
        mouseX = x;
        mouseY = y;
        mousePosKnown = true;
        prevAbsX = x;
        prevAbsY = y;
        havePrevAbs = true;
    }

    /** Absolute motion to (x,y); deltas inferred from last absolute position (if known). */
    public void moveTo(float x, float y) {
        if (havePrevAbs) {
            move(x - prevAbsX, y - prevAbsY);
        }
        mouseX = x;
        mouseY = y;
        mousePosKnown = true;
        prevAbsX = x;
        prevAbsY = y;
        havePrevAbs = true;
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
            case AXIS_WHEEL: return wheelAccum;
            case AXIS_MOVE_X: return moveXAccum;
            case AXIS_MOVE_Y: return moveYAccum;
            default: return 0f;
        }
    }

    public float value(String code) {
        if (code == null) return 0f;
        switch (code) {
            case VAL_POS_X: return mousePosKnown ? mouseX : Float.NaN;
            case VAL_POS_Y: return mousePosKnown ? mouseY : Float.NaN;
            default: return 0f;
        }
    }

    // -------- Direct accessors (optional convenience) --------
    public boolean hasMousePos() { return mousePosKnown; }
    public float getMouseX() { return mouseX; }
    public float getMouseY() { return mouseY; }
}
