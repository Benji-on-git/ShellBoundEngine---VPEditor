package com.daddyzilla.rig;

/**
 * Callback bridge from the native RIG window to Java.
 * 
 * Event type mapping (matches RigWin.c):
 *   Keys:   0=PRESS, 1=RELEASE, 2=TYPED (optional)
 *   Mouse:  0=MOVE, 1=DOWN, 2=UP, 3=WHEEL, 4=ENTER, 5=EXIT, 6=DRAG
 *
 * Buttons (convention):
 *   0=LEFT, 1=RIGHT, 2=MIDDLE
 */
public interface RigCallbacks {

  /* ===== Key event types ===== */
  int KEY_PRESS   = 0;
  int KEY_RELEASE = 1;
  int KEY_TYPED   = 2;
  // short aliases some code may reference
  int PRESS   = KEY_PRESS;
  int RELEASE = KEY_RELEASE;
  int TYPED   = KEY_TYPED;

  /* ===== Mouse event types ===== */
  int MOUSE_MOVE  = 0;
  int MOUSE_DOWN  = 1;
  int MOUSE_UP    = 2;
  int MOUSE_WHEEL = 3;
  int MOUSE_ENTER = 4;
  int MOUSE_EXIT  = 5;
  int MOUSE_DRAG  = 6;
  // short aliases
  int MOVE  = MOUSE_MOVE;
  int DOWN  = MOUSE_DOWN;
  int UP    = MOUSE_UP;
  int WHEEL = MOUSE_WHEEL;
  int ENTER = MOUSE_ENTER;
  int EXIT  = MOUSE_EXIT;
  int DRAG  = MOUSE_DRAG;

  /* ===== Mouse buttons ===== */
  int BUTTON_LEFT   = 0;
  int BUTTON_RIGHT  = 1;
  int BUTTON_MIDDLE = 2;

  /**
   * Key callback.
   * @param type      KEY_PRESS / KEY_RELEASE / KEY_TYPED
   * @param keycode   platform scancode or your enum code
   * @param modifiers bitmask (impl-defined)
   * @param timeNanos monotonic timestamp from native side
   */
  void onKey(int type, int keycode, int modifiers, long timeNanos);

  /**
   * Mouse callback.
   * @param type        MOVE/DOWN/UP/WHEEL/ENTER/EXIT/DRAG
   * @param x           client x
   * @param y           client y
   * @param button      BUTTON_LEFT/RIGHT/MIDDLE or -1 when not applicable
   * @param wheelDelta  +1/-1 per notch (0 when not a wheel event)
   * @param modifiers   bitmask (impl-defined)
   * @param timeNanos   monotonic timestamp from native side
   */
  void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos);

  /**
   * Resize callback (client area).
   */
  void onResize(int width, int height);
}
