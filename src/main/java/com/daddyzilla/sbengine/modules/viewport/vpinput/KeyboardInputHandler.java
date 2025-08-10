package com.daddyzilla.sbengine.modules.viewport.vpinput;

import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * KeyboardHandlerInput
 * Thin KeyAdapter that forwards key events to the engine's InputManager.
 */
public final class KeyboardInputHandler extends KeyAdapter {

    private final InputManager input;
    private final boolean consumeEvents;

    /**
     * @param input         your engine's InputManager (must not be null)
     * @param consumeEvents if true, consumes forwarded KeyEvents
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

    @Override
    public void keyPressed(KeyEvent e) {
        input.keyPressed(e);
        if (consumeEvents) e.consume();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        input.keyReleased(e);
        if (consumeEvents) e.consume();
    }

    /**
     * Convenience: attach this handler and nudge focus so key events start flowing.
     */
    public void attachTo(Component c) {
        if (c == null) return;
        c.addKeyListener(this);
        c.setFocusable(true);
        c.requestFocusInWindow();
    }
}
