package com.daddyzilla.rig;

public final class Rig {
  private Rig() {}

  // Native entry points implemented in RigWin.dll
  public static native void init();
  public static native void shutdown();
  public static native void poll();
  public static native void waitEvents();
  public static native void present(long hwnd, int[] pixels, int w, int h);
}
