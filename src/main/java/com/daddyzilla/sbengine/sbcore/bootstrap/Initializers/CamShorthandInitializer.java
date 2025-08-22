package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;

import java.lang.reflect.Method;

/**
 * Registers a canonical camera resize handler ("camera.setViewport") and
 * a large set of aliases/synonyms that resolve to it.
 *
 * Call once during boot, after AccessManager.initialize(...).
 */
public final class CamShorthandInitializer {
    private CamShorthandInitializer() {}

    private static volatile boolean INITIALIZED = false;

    public static void init() {
        if (INITIALIZED) return;
        synchronized (CamShorthandInitializer.class) {
            if (INITIALIZED) return;

            AccessManager am = SBAccess.getAccessManager();

            // --- Canonical handler: camera.setViewport(camera, width, height) ---
            am.registerMethod("camera.setViewport", args -> {
                if (args.length < 3) {
                    throw new IllegalArgumentException("camera.setViewport(camera, width, height)");
                }
                Object cam = args[0];
                int w = ((Number) args[1]).intValue();
                int h = ((Number) args[2]).intValue();
                if (cam == null) return null;

                Class<?> c = cam.getClass();

                // Try setViewportSize(int,int)
                Method m = find(c, "setViewportSize", int.class, int.class);
                if (m != null) { invoke(m, cam, w, h); return null; }

                // Try setViewportSize(float,float)
                m = find(c, "setViewportSize", float.class, float.class);
                if (m != null) { invoke(m, cam, (float) w, (float) h); return null; }

                // Try setViewport(int,int)
                m = find(c, "setViewport", int.class, int.class);
                if (m != null) { invoke(m, cam, w, h); return null; }

                // Try width/height pair (int)
                Method mw = find(c, "setViewportWidth",  int.class);
                Method mh = find(c, "setViewportHeight", int.class);
                if (mw != null && mh != null) {
                    invoke(mw, cam, w);
                    invoke(mh, cam, h);
                    return null;
                }

                // Try width/height pair (float)
                mw = find(c, "setViewportWidth",  float.class);
                mh = find(c, "setViewportHeight", float.class);
                if (mw != null && mh != null) {
                    invoke(mw, cam, (float) w);
                    invoke(mh, cam, (float) h);
                    return null;
                }

                // If nothing matched, ignore silently to stay forgiving.
                return null;
            });

            // --- Aliases (all resolve to "camera.setViewport") ---
            aliasAll(am, "camera.setViewport",
                // direct forms
                "camera.setViewport",
                "camera.SetViewport",
                "Camera.SetViewport",
                "Camera.Setviewport",
                "Camera.setviewport",
                "camera.setviewport",

                // display-ish
                "cameradisplay",
                "cameraDisplay",
                "CameraDisplay",
                "Cameradisplay",
                "camera.display",
                "camera.Display",
                "Camera.Display",
                "Camera.display",

                // main display
                "maindisplay",
                "mainDisplay",
                "MainDisplay",
                "Maindisplay",
                "main.display",
                "main.Display",
                "Main.Display",
                "Main.display",
                "Display",
                "display",

                // view-ish
                "CameraView",
                "cameraView",
                "cameraview",
                "Cameraview",
                "Camera.View",
                "camera.View",
                "camera.view",
                "Camera.view",
                "View",
                "view",

                // screen-ish
                "MainScreen",
                "Mainscreen",
                "mainScreen",
                "mainscreen",
                "Main.Screen",
                "Main.screen",
                "main.Screen",
                "main.screen",
                "ScreenDisplay",
                "Screendisplay",
                "screendisplay",
                "screenDisplay",
                "Screen",
                "screen",

                // NEW: camera size / resize variants
                "camerasize",
                "Camerasize",
                "CameraSize",
                "Cam",
                "cam",
                "CamResize",
                "Camresize",
                "camResize",
                "camresize",
                "Camsize",
                "camsize",
                "camSize"
            );

            INITIALIZED = true;
        }
    }

    // ---------- helpers ----------
    private static Method find(Class<?> c, String name, Class<?>... params) {
        try { return c.getMethod(name, params); } catch (NoSuchMethodException e) { return null; }
    }
    private static void invoke(Method m, Object target, Object... args) {
        try { m.invoke(target, args); } catch (Throwable ignored) { /* forgiving */ }
    }
    private static void aliasAll(AccessManager am, String canonical, String... names) {
        for (String n : names) {
            am.alias(n, canonical);
            am.alias(n.toLowerCase(), canonical); // case-insensitive convenience
        }
    }
}
