package com.daddyzilla.rig;


public interface RigCallbacks {
  // key: type 0=PRESS 1=RELEASE 2=TYPED (if you want), keycode is your SBKey enum ordinal or a scancode
  void onKey(int type, int keycode, int modifiers, long timeNanos);
  // mouse: type 0=MOVE 1=DOWN 2=UP 3=WHEEL 4=ENTER 5=EXIT 6=DRAG
  void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos);
  void onResize(int width, int height);
}
