package com.daddyzilla.rig;

import java.io.File;
import java.net.URI;

public class RigWindow {
  static {
    UnsatisfiedLinkError last = null;

    // 1) Normal library search (PATH / java.library.path)
    try {
      System.loadLibrary("RigWin");
      Rig.init();
      last = null;
    } catch (UnsatisfiedLinkError e1) {
      last = e1;

      // 2) Explicit override: -Drig.dll=C:\full\path\RigWin.dll
      String override = System.getProperty("rig.dll");
      if (override != null && !override.isBlank()) {
        try {
          System.load(new File(override).getAbsolutePath());
          Rig.init();
          last = null;
        } catch (UnsatisfiedLinkError e2) {
          last = e2;
        }
      }

      // 3) Probe relative locations (e.g. ...\bin\)
      if (last != null) {
        try {
          URI codeSrc = RigWindow.class.getProtectionDomain().getCodeSource().getLocation().toURI();
          File base = new File(codeSrc).getParentFile(); // …\bin
          String[] rels = {
            "RigWin.dll",
            "..\\RigWin.dll",
            "..\\..\\RigWin.dll",
            "..\\..\\src\\main\\java\\com\\daddyzilla\\native\\windows\\RigWin.dll"
          };
          for (String rel : rels) {
            File cand = new File(base, rel).getCanonicalFile();
            if (cand.isFile()) {
              System.load(cand.getAbsolutePath());
              Rig.init();
              last = null;
              break;
            }
          }
        } catch (Throwable ignore) {}
      }

      // 4) Final hardcoded path (fits your tree; adjust if moved)
      if (last != null) {
        try {
          System.load("C:\\Users\\benja\\OneDrive\\Desktop\\ShellBound\\ShellBoundEngine\\src\\main\\java\\com\\daddyzilla\\native\\windows\\RigWin.dll");
          Rig.init();
          last = null;
        } catch (UnsatisfiedLinkError e4) {
          last = e4;
        }
      }

      if (last != null) {
        throw new UnsatisfiedLinkError("RigWin.dll not found. Put it on PATH / java.library.path, "
          + "or pass -Drig.dll=<full path>. Last error: " + last.getMessage());
      }
    }
  }

  private final long handle;
  private final RigCallbacks cb;

  public RigWindow(Desc d, RigCallbacks cb) {
    this.cb = cb;
    this.handle = create(d.title, d.width, d.height, d.resizable, d.visible);
    if (this.handle == 0L) throw new IllegalStateException("RigWindow.create returned 0");
    registerCallbacks(handle, cb);
  }

  public void close()             { destroy(handle); }
  public int  width()             { return getWidth(handle); }
  public int  height()            { return getHeight(handle); }
  public void setTitle(String t)  { setTitle(handle, t); }
  public void show()              { setVisible(handle, true); }
  public void hide()              { setVisible(handle, false); }
  /** Give this window keyboard focus immediately. */
  public void requestFocus()      { focus(handle); }
  public long getHandle()         { return this.handle; }

  /** Borderless-aware maximize (see RigWin.c). */
  public void maximize()          { maximize(handle); }
  /** Toggle decorations (true=bordered, false=borderless). */
  public void setDecorated(boolean decorated) { setDecorated(handle, decorated); }

  // ===== Native hooks (must match RigWin.c JNI) =====
  private static native long create(String title, int w, int h, boolean resizable, boolean visible);
  private static native void destroy(long hwnd);
  private static native void setTitle(long hwnd, String title);
  private static native int  getWidth(long hwnd);
  private static native int  getHeight(long hwnd);
  private static native void setVisible(long hwnd, boolean visible);
  private static native void registerCallbacks(long hwnd, RigCallbacks cb);
  private static native void focus(long hwnd);

  // NEW:
  private static native void maximize(long hwnd);
  private static native void setDecorated(long hwnd, boolean decorated);

  // Simple descriptor
  public static final class Desc {
    public String title = "SBEngine";
    public int width = 1280, height = 720;
    public boolean resizable = true, visible = true;
  }
}
