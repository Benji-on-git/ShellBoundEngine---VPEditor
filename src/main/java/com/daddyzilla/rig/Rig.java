package com.daddyzilla.rig;

public final class Rig {
  private Rig() {}

  static {
    // Try java.library.path first (expects RigWin.dll)
    try {
      System.loadLibrary("RigWin");
    } catch (UnsatisfiedLinkError e) {
      // Fallback: absolute path (uncomment & adjust if you prefer a hard load)
      // System.load("C:\\Users\\benja\\OneDrive\\Desktop\\ShellBound\\ShellBoundEngine\\src\\main\\java\\com\\daddyzilla\\native\\windows\\RigWin.dll");
      throw e;
    }
  }

  // Native entry points implemented in RigWin.dll
  public static native void init();
  public static native void shutdown();
  public static native void poll();
  public static native void waitEvents();
  public static native void present(long hwnd, int[] pixels, int w, int h);
}
