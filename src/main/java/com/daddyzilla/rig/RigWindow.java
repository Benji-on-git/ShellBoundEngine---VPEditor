package com.daddyzilla.rig;

public class RigWindow {
  private final long handle; // native pointer/ID
  private final RigCallbacks cb;

  public RigWindow(Desc d, RigCallbacks cb) {
    this.cb = cb;
    this.handle = create(d.title, d.width, d.height, d.resizable, d.visible);
    registerCallbacks(handle, cb);
  }

  public void close()             { destroy(handle); }
  public int  width()             { return getWidth(handle); }
  public int  height()            { return getHeight(handle); }
  public void setTitle(String t)  { setTitle(handle, t); }
  public void show()              { setVisible(handle, true); }   // changed
  public void hide()              { setVisible(handle, false); }  // changed
  public void requestFocus()      { focus(handle); }

  // ---- native (names must match C exactly) ----
  private static native long create(String title, int w, int h, boolean resizable, boolean visible);
  private static native void destroy(long hwnd);
  private static native void setTitle(long hwnd, String title);
  private static native int  getWidth(long hwnd);
  private static native int  getHeight(long hwnd);
  private static native void setVisible(long hwnd, boolean visible); // changed
  private static native void focus(long hwnd);
  private static native void registerCallbacks(long hwnd, RigCallbacks cb);

  public static final class Desc {
    public String title = "SBEngine";
    public int width = 1280, height = 720;
    public boolean resizable = true, visible = true;
  }
}
