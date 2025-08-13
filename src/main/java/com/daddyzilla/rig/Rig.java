package com.daddyzilla.rig;

public final class Rig {
  static { System.loadLibrary("RigWin"); }
  private Rig() {}

  public static native void init();
  public static native void shutdown();
  public static native void poll();
  public static native void waitEvents();

  // NEW: push ARGB buffer to the window
  public static native void present(long hwnd, int[] argb, int width, int height);
}
