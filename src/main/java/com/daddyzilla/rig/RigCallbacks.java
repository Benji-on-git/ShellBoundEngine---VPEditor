package com.daddyzilla.rig;

/**
 * Java side of the native callbacks. Must match rigwin.c signatures:
 *  onKey   -> (int type, int keycode, int mods, long timeNanos)
 *  onMouse -> (int type, int x, int y, int button, int wheelDelta, int mods, long timeNanos)
 *  onResize-> (int w, int h)
 */
public interface RigCallbacks {
    // Key types (match rigwin.c)
    int KEY_PRESS   = 0;
    int KEY_RELEASE = 1;

    // Mouse types (match rigwin.c)
    int MOUSE_MOVE  = 0;
    int MOUSE_DOWN  = 1;
    int MOUSE_UP    = 2;
    int MOUSE_WHEEL = 3;
    int MOUSE_ENTER = 4;
    int MOUSE_EXIT  = 5;
    int MOUSE_DRAG  = 6;

    // Button ids (match rigwin.c mapping)
    int BUTTON_LEFT   = 0;
    int BUTTON_RIGHT  = 1;
    int BUTTON_MIDDLE = 2;

    void onKey(int type, int keycode, int modifiers, long timeNanos);
    void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos);
    void onResize(int w, int h);
}
