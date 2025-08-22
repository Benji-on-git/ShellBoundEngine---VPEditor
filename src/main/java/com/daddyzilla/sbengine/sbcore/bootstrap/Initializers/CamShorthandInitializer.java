/**
 * ============================================================
 *  SBEngine – CamShorthandInitializer
 * ============================================================
 *  Layer: Bootstrap / Initializers
 *
 *  Purpose
 *  -------
 *  Registers a single, canonical camera-resize handler under the
 *  method name {@code "camera.setViewport"} and wires a large set
 *  of human-friendly aliases (e.g. {@code "display"}, {@code "view"},
 *  {@code "CameraView"}, {@code "screen"}, etc.) to resolve to it.
 *
 *  What the handler does
 *  ---------------------
 *  Invoking {@code camera.setViewport(camera, width, height)} will:
 *    1) Reflect on the provided camera object and try, in order:
 *       • {@code setViewportSize(int,int)}
 *       • {@code setViewportSize(float,float)}
 *       • {@code setViewport(int,int)}
 *       • {@code setViewportWidth(int/float)} + {@code setViewportHeight(int/float)}
 *    2) If none of the above are found, the call is ignored (forgiving, no throw).
 *
 *  When to call
 *  ------------
 *  Call {@link #init()} once during boot, **after** {@link AccessManager} /
 *  {@link SBAccess} have been initialized:
 *
 *    AccessManager.initialize(...);
 *    CamShorthandInitializer.init();
 *
 *  Aliases
 *  -------
 *  A curated list of synonyms (mixed case, dotted forms, etc.) are registered to
 *  resolve to {@code "camera.setViewport"}. Canonical name is never aliased to itself.
 *  Both original and lowercase variants are considered; duplicates are deduped.
 *
 *  Arguments
 *  ---------
 *  • {@code camera}:  any object exposing one of the methods above.
 *  • {@code width}:   {@code int} (or convertible number).
 *  • {@code height}:  {@code int} (or convertible number).
 *
 *  Thread-safety
 *  -------------
 *  Registration is guarded via double-checked locking on this class. Reflection
 *  and invocation are best-effort and swallow target-method exceptions to keep
 *  the bootstrap path resilient.
 *
 *  Error handling
 *  --------------
 *  • If fewer than 3 args are provided, an {@link IllegalArgumentException} is thrown.
 *  • If no matching setter exists on the camera, the call is a no-op.
 *  • Any reflective invocation failures are suppressed (by design).
 *
 *  Rationale
 *  ---------
 *  This initializer lets plugins and runtime scripts use intuitive names
 *  (like "display", "view", "screen", etc.) while keeping a single canonical
 *  behavior with loose coupling to the camera implementation.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;

/**
 * Registers a canonical camera resize handler ("camera.setViewport") and
 * a set of aliases/synonyms that resolve to it.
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

                // If nothing matched, ignore to stay forgiving.
                return null;
            });

            // --- Aliases (all resolve to "camera.setViewport") ---
            aliasAll(am, "camera.setViewport",
                // direct forms (canonical removed to avoid self-alias)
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

                // camera size / resize variants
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
        try { return c.getMethod(name, params); }
        catch (NoSuchMethodException e) { return null; }
    }

    private static void invoke(Method m, Object target, Object... args) {
        try { m.invoke(target, args); }
        catch (Throwable ignored) { /* forgiving */ }
    }

    /**
     * Registers aliases safely:
     * - Skips any alias equal to the canonical (case-sensitive or insensitive).
     * - Adds both original and lowercase forms, but deduplicates.
     * - Avoids aliasing the lowercase form if it equals the canonical lowercase.
     */
    private static void aliasAll(AccessManager am, String canonical, String... names) {
        final String canonLower = canonical.toLowerCase();

        LinkedHashSet<String> candidates = new LinkedHashSet<>();
        for (String n : names) {
            if (n == null) continue;
            String s = n.trim();
            if (s.isEmpty()) continue;

            // Skip exact or case-insensitive canonical to avoid self-alias
            if (s.equals(canonical) || s.equalsIgnoreCase(canonical)) continue;

            candidates.add(s);

            String lower = s.toLowerCase();
            if (!lower.equals(s) && !lower.equals(canonLower)) {
                candidates.add(lower);
            }
        }

        for (String alias : candidates) {
            // Final guard: never alias canonical to itself
            if (alias.equals(canonical) || alias.equalsIgnoreCase(canonical)) continue;
            am.alias(alias, canonical);
        }
    }
}
