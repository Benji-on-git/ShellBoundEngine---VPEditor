package com.daddyzilla.rig;

import java.io.File;
import java.net.URI;

/** JNI entrypoints & robust native loader for RigWin.dll */
public final class Rig {
    static {
        UnsatisfiedLinkError last = null;

        // 1) Normal: java.library.path (System.loadLibrary)
        try {
            System.loadLibrary("RigWin");
            last = null;
        } catch (UnsatisfiedLinkError e1) {
            last = e1;

            // 2) Explicit override: -Drig.dll=C:\full\path\RigWin.dll
            String override = System.getProperty("rig.dll");
            if (override != null && !override.isBlank()) {
                try {
                    System.load(new File(override).getAbsolutePath());
                    last = null;
                } catch (UnsatisfiedLinkError e2) {
                    last = e2;
                }
            }

            // 3) Probe relative to class location (e.g., ...\bin -> look for dll nearby)
            if (last != null) {
                try {
                    URI codeSrc = Rig.class.getProtectionDomain().getCodeSource().getLocation().toURI();
                    File base = new File(codeSrc).getParentFile(); // e.g. ...\bin
                    String[] rels = {
                        "RigWin.dll",
                        "..\\RigWin.dll",
                        "..\\..\\RigWin.dll",
                        // your repo layout:
                        "..\\..\\src\\main\\java\\com\\daddyzilla\\native\\windows\\RigWin.dll"
                    };
                    for (String rel : rels) {
                        File cand = new File(base, rel).getCanonicalFile();
                        if (cand.isFile()) {
                            System.load(cand.getAbsolutePath());
                            last = null;
                            break;
                        }
                    }
                } catch (Throwable ignore) {}
            }

            // 4) Final hardcoded path (adjust if you move it)
            if (last != null) {
                try {
                    System.load("C:\\Users\\benja\\OneDrive\\Desktop\\ShellBound\\ShellBoundEngine\\src\\main\\java\\com\\daddyzilla\\native\\windows\\RigWin.dll");
                    last = null;
                } catch (UnsatisfiedLinkError e4) {
                    last = e4;
                }
            }

            if (last != null) {
                throw new UnsatisfiedLinkError(
                    "RigWin.dll not found. Put it on -Djava.library.path or pass -Drig.dll=<full path>. " +
                    "Last error: " + last.getMessage());
            }
        }
    }

    private Rig() {}

    // ===== JNI entrypoints (match RigWin.c) =====
    public static native void init();
    public static native void shutdown();
    public static native void poll();
    public static native void waitEvents();
    public static native void present(long hwnd, int[] pixels, int w, int h);
}
