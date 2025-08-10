package com.daddyzilla.sbengine.modules.viewport.vpinput;

import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Set;

/** Collects key states for the viewport editor. */
public class InputManager implements KeyListener {

    private final Set<String> pressedKeys = new HashSet<>();

    /* -------------------------------------------------------------- */
    /*  OPTIONAL GLOBAL DISPATCHER                                    */
    /* -------------------------------------------------------------- */
    /** Call once at start-up so key events are caught
     *  even when Swing focus moves to tool-windows. */
    public void installGlobalDispatcher() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
            .addKeyEventDispatcher(new KeyEventDispatcher() {
                @Override public boolean dispatchKeyEvent(KeyEvent e) {
                    switch (e.getID()) {
                        case KeyEvent.KEY_PRESSED  -> keyPressed (e);
                        case KeyEvent.KEY_RELEASED -> keyReleased(e);
                    }
                    return false;   // let focused component also receive the event
                }
            });
    }

    /* -------------------------------------------------------------- */
    /*  POLLING (future mouse / wheel)                                */
    /* -------------------------------------------------------------- */
    public void pollInput() {/* placeholder */}

    /* -------------------------------------------------------------- */
    /*  KeyListener implementation                                    */
    /* -------------------------------------------------------------- */
    @Override public void keyPressed (KeyEvent e){ pressedKeys.add(normalize(e)); }
    @Override public void keyReleased(KeyEvent e){ pressedKeys.remove(normalize(e)); }
    @Override public void keyTyped   (KeyEvent e){}

    public boolean isKeyDown(String n){ return pressedKeys.contains(n.toUpperCase()); }

    private static String normalize(KeyEvent e){
        return switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT  -> "LEFT";
            case KeyEvent.VK_RIGHT -> "RIGHT";
            case KeyEvent.VK_UP    -> "UP";
            case KeyEvent.VK_DOWN  -> "DOWN";
            case KeyEvent.VK_W     -> "W";
            case KeyEvent.VK_S     -> "S";
            case KeyEvent.VK_A     -> "A";
            default -> KeyEvent.getKeyText(e.getKeyCode()).toUpperCase();
        };
    }
}
