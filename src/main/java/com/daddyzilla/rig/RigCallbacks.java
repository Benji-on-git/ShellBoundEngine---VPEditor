package com.daddyzilla.rig;

/**
 * Must match RigWin.c constants and method signatures.
 */
public interface RigCallbacks {
    // Key types
    int KEY_PRESS   = 0;
    int KEY_RELEASE = 1;

    // Mouse types
    int MOUSE_MOVE  = 0;
    int MOUSE_DOWN  = 1;
    int MOUSE_UP    = 2;
    int MOUSE_WHEEL = 3;
    int MOUSE_ENTER = 4;
    int MOUSE_EXIT  = 5;
    int MOUSE_DRAG  = 6;

    // Mouse buttons
    int BUTTON_LEFT   = 0;
    int BUTTON_RIGHT  = 1;
    int BUTTON_MIDDLE = 2;

    void onKey(int type, int keycode, int modifiers, long timeNanos);
    void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos);
    void onResize(int w, int h);
}
