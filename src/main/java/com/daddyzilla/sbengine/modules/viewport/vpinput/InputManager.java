package com.daddyzilla.sbengine.modules.viewport.vpinput;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Headless input collector for the viewport editor (no AWT/Swing). */
public final class InputManager {

    /** Canonical, uppercased key names currently held down (e.g., "W", "LEFT", "ESC"). */
    private final Set<String> pressedKeys = new HashSet<>();

    /** Optional: user-defined keycode→name overrides (for your RIG key map). */
    private final Map<Integer, String> keycodeOverrides = new HashMap<>();

    /** Headless: nothing to install anymore. Kept for API compatibility. */
    public void installGlobalDispatcher() { /* no-op */ }

    /** Poll hook (kept for symmetry / future use). */
    public void pollInput() { /* no-op */ }

    /** Query by canonical name (case-insensitive). */
    public boolean isKeyDown(String name) {
        if (name == null) return false;
        return pressedKeys.contains(canon(name));
    }

    /** Allow external systems to mark a key as down by name. */
    public void keyDown(String name) {
        if (name != null) pressedKeys.add(canon(name));
    }

    /** Allow external systems to mark a key as up by name. */
    public void keyUp(String name) {
        if (name != null) pressedKeys.remove(canon(name));
    }

    /** Clear all pressed keys (e.g., on focus loss). */
    public void clearAll() {
        pressedKeys.clear();
    }

    /** Bind/override a RIG keycode to a canonical name (e.g., bind(27,"ESC")). */
    public void bind(int keycode, String name) {
        if (name == null) return;
        keycodeOverrides.put(keycode, canon(name));
    }

    // ------------------------------------------------------------------------
    // RIG bridge: call this from RigCallbacks.onKey(...)
    // type: 0=PRESS, 1=RELEASE, 2=TYPED (ignored here)
    // keycode: your SBKey/scancode from RIG
    // ------------------------------------------------------------------------
    public void onKey(int type, int keycode, int modifiers, long timeNanos) {
        String name = mapKeycodeToName(keycode);
        if (name == null) return; // unknown keycode -> ignore
        switch (type) {
            case 0: pressedKeys.add(name); break;     // PRESS
            case 1: pressedKeys.remove(name); break;  // RELEASE
            default: /* TYPED or others: ignore here */ break;
        }
    }

    // -------------------- mapping helpers -----------------------------------

    private String mapKeycodeToName(int keycode) {
        // 1) explicit overrides win
        String ov = keycodeOverrides.get(keycode);
        if (ov != null) return ov;

        // 2) common ASCII letters/digits
        if (keycode >= 'a' && keycode <= 'z') return String.valueOf((char)(keycode - 32)); // to upper
        if (keycode >= 'A' && keycode <= 'Z') return String.valueOf((char) keycode);
        if (keycode >= '0' && keycode <= '9') return String.valueOf((char) keycode);

        // 3) common control keys by typical codes (adjust via bind(...) if different on your RIG)
        if (keycode == 27)  return "ESC";
        if (keycode == 9)   return "TAB";
        if (keycode == 13)  return "ENTER";
        if (keycode == 32)  return "SPACE";

        // Arrow keys — if your RIG uses different codes, bind them at startup.
        if (keycode == 37)  return "LEFT";
        if (keycode == 38)  return "UP";
        if (keycode == 39)  return "RIGHT";
        if (keycode == 40)  return "DOWN";

        // F1..F12 (typical PC virtual-key range). Bind if different.
        if (keycode >= 112 && keycode <= 123) return "F" + (keycode - 111);

        // Couldn’t guess: let caller bind() it explicitly.
        return null;
    }

    private static String canon(String name) {
        return name.trim().toUpperCase();
    }
}
