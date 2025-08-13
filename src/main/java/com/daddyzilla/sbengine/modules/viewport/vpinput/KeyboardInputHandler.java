package com.daddyzilla.sbengine.modules.viewport.vpinput;

/**
 * Headless keyboard handler that forwards RIG key events to InputManager.
 * No AWT/Swing dependencies.
 */
public final class KeyboardInputHandler {

    private final InputManager input;
    private final boolean consumeEvents;

    /**
     * @param input         your engine's InputManager (must not be null)
     * @param consumeEvents if true, return value from handlers is 'consumed'
     */
    public KeyboardInputHandler(InputManager input, boolean consumeEvents) {
        if (input == null) throw new IllegalArgumentException("input == null");
        this.input = input;
        this.consumeEvents = consumeEvents;
    }

    /** Defaults to consuming events. */
    public KeyboardInputHandler(InputManager input) {
        this(input, true);
    }

    /**
     * RIG bridge: call from RigCallbacks.onKey(type, keycode, modifiers, timeNanos).
     * type: 0=PRESS, 1=RELEASE, 2=TYPED (ignored)
     * @return true if the event should be considered consumed.
     */
    public boolean onKey(int type, int keycode, int modifiers, long timeNanos) {
        input.onKey(type, keycode, modifiers, timeNanos);
        return consumeEvents;
    }

    /** Convenience wrappers if you prefer explicit press/release calls. */
    public boolean onPress(int keycode, int modifiers, long timeNanos) {
        return onKey(0, keycode, modifiers, timeNanos);
    }
    public boolean onRelease(int keycode, int modifiers, long timeNanos) {
        return onKey(1, keycode, modifiers, timeNanos);
    }
}
