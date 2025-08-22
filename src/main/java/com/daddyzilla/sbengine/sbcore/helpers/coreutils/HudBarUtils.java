/**
 * ============================================================
 *  SBEngine – HudBarUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides helper utilities for HUD bars containing interactive
 *  toggle elements. Handles chrome drawing, inline row layout,
 *  toggle rendering, mouse routing, and dirty-state checks.
 *  Uses reflection to avoid hard dependencies on specific toggle
 *  base classes, allowing flexible integration.
 *
 *  Features
 *  --------
 *  • Background chrome:
 *      - {@link #drawBarBackground(SBRawImage, int, int, int, int, int, int, int)}
 *        Renders rounded bar background with stroke + fill.
 *
 *  • Layout:
 *      - {@link #layoutRow(List, int, int, int, int, int, int)}
 *        Lays out toggles left-to-right in a single row, respecting
 *        preferred width, min/max clamps, and gaps.
 *
 *  • Drawing:
 *      - {@link #drawToggles(SBRawImage, List)}
 *        Iterates and calls each toggle’s `draw(SBGraphics2D)`.
 *
 *  • Mouse routing:
 *      - Routes move, down, up, scroll events to the toggle under
 *        the cursor. Uses bounds() to detect hits.
 *      - Clears hover state on others when leaving.
 *
 *  • Dirty helpers:
 *      - {@link #anyDirty(List)} → true if any toggle reports dirty.  
 *      - {@link #clearDirty(List)} → clears dirty state on all toggles.
 *
 *  Expected toggle methods (reflection)
 *  ------------------------------------
 *  Optional/expected signatures on a toggle instance:
 *    void   setBounds(int x, int y, int w, int h)  
 *    int    getX(), getY(), getW(), getH()  
 *    int    getPreferredWidth(int height)  
 *    void   draw(SBGraphics2D g)  
 *    void   onMouseMove(int x, int y)  
 *    void   onMouseDown(int x, int y, int button)  
 *    void   onMouseUp(int x, int y, int button)  
 *    void   onMouseScroll(int deltaY)  
 *    boolean isDirty()  
 *    void   clearDirty()  
 *
 *  Usage
 *  -----
 *    HudBarUtils.layoutRow(toggles, 10, 5, 24, 4, 32, 128);
 *    HudBarUtils.drawBarBackground(dst, 0, 0, 800, 40, 0xFF333333, 0xFFAAAAAA, 6);
 *    HudBarUtils.drawToggles(dst, toggles);
 *    HudBarUtils.routeMouseMove(toggles, mouseX, mouseY);
 *
 *  Rationale
 *  ---------
 *  Decouples HUD bar rendering and toggle interaction logic from
 *  specific toggle implementations. Provides a safe, reflection-
 *  driven abstraction layer that allows experimental or evolving
 *  toggle APIs without breaking higher-level HUD rendering code.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Helper utilities for HudBar:
 * - Background chrome (rounded rect)
 * - Inline row layout for toggles
 * - Draw all toggles
 * - Mouse routing to toggles (move/down/up/scroll)
 * - Dirty checks (any toggle dirty?)
 *
 * Reflection is used so we don't hard-depend on specific ToggleBase signatures.
 * Expected (optional) methods on a toggle instance:
 *   void   setBounds(int x, int y, int w, int h)
 *   int    getX(), getY(), getW(), getH()
 *   int    getPreferredWidth(int height)  // optional; fallback = height * 2
 *   void   draw(SBGraphics2D g)
 *   void   onMouseMove(int x, int y)
 *   void   onMouseDown(int x, int y, int button)
 *   void   onMouseUp(int x, int y, int button)
 *   void   onMouseScroll(int deltaY)
 *   boolean isDirty()
 *   void   clearDirty()
 */
public final class HudBarUtils {

    private HudBarUtils() {}

    /* =========================
     * Chrome (background)
     * ========================= */

    public static void drawBarBackground(SBRawImage dst, int x, int y, int w, int h,
                                         int bgARGB, int strokeARGB, int cornerRadius) {
        SBGraphics2D g = new SBGraphics2D(dst);
        g.setColor(bgARGB);
        FrameworkUtils.fillRoundRect(g, x, y, w, h, cornerRadius, cornerRadius);
        g.setColor(strokeARGB);
        FrameworkUtils.drawRoundRect(g, x, y, w, h, cornerRadius, cornerRadius);
    }

    /* =========================
     * Layout
     * ========================= */

    /**
     * Lay out toggles left-to-right in a single row.
     *
     * @param toggles list of toggle objects (ToggleBase or compatible)
     * @param startX  left x of content area (inside the bar)
     * @param y       top y for toggles
     * @param height  common height for each toggle
     * @param gapX    horizontal gap between toggles
     * @param minW    min width per toggle (fallback if no preferred width)
     * @param maxW    max width per toggle (clamp preferred width)
     * @return the x position right after the last toggle (useful for right-aligned groups)
     */
    public static int layoutRow(List<?> toggles, int startX, int y, int height, int gapX, int minW, int maxW) {
        int x = startX;
        for (Object t : toggles) {
            int w = preferredWidth(t, height);
            if (w <= 0) w = Math.max(height * 2, minW);
            w = clamp(w, minW, maxW);
            setBounds(t, x, y, w, height);
            x += w + Math.max(0, gapX);
        }
        return x;
    }

    /* =========================
     * Draw
     * ========================= */

    /** Draw each toggle into the given destination image. */
    public static void drawToggles(SBRawImage dst, List<?> toggles) {
        SBGraphics2D g = new SBGraphics2D(dst);
        for (Object t : toggles) {
            invoke(t, "draw", new Class<?>[]{SBGraphics2D.class}, g);
        }
    }

    /* =========================
     * Mouse routing
     * ========================= */

    /** Route onMouseMove in screen-space to the toggle under (mx,my). */
    public static boolean routeMouseMove(List<?> toggles, int mx, int my) {
        Object hit = hitTest(toggles, mx, my);
        if (hit != null) {
            int[] b = bounds(hit);
            int lx = mx - b[0], ly = my - b[1];
            invoke(hit, "onMouseMove", new Class<?>[]{int.class, int.class}, lx, ly);
            // Optional: notify others they've been left
            for (Object t : toggles) {
                if (t != hit) invoke(t, "onMouseMove", new Class<?>[]{int.class, int.class}, -1, -1);
            }
            return true;
        } else {
            // no hit: clear hover on all
            for (Object t : toggles) invoke(t, "onMouseMove", new Class<?>[]{int.class, int.class}, -1, -1);
            return false;
        }
    }

    /** Route onMouseDown in screen-space; returns true if any toggle handled it. */
    public static boolean routeMouseDown(List<?> toggles, int mx, int my, int button) {
        Object hit = hitTest(toggles, mx, my);
        if (hit == null) return false;
        int[] b = bounds(hit);
        int lx = mx - b[0], ly = my - b[1];
        invoke(hit, "onMouseDown", new Class<?>[]{int.class, int.class, int.class}, lx, ly, button);
        return true;
    }

    /** Route onMouseUp in screen-space; returns true if any toggle handled it. */
    public static boolean routeMouseUp(List<?> toggles, int mx, int my, int button) {
        Object hit = hitTest(toggles, mx, my);
        if (hit == null) return false;
        int[] b = bounds(hit);
        int lx = mx - b[0], ly = my - b[1];
        invoke(hit, "onMouseUp", new Class<?>[]{int.class, int.class, int.class}, lx, ly, button);
        return true;
    }

    /** Route mouse scroll; if over a toggle call its onMouseScroll, else return false. */
    public static boolean routeMouseScroll(List<?> toggles, int mx, int my, int deltaY) {
        Object hit = hitTest(toggles, mx, my);
        if (hit == null) return false;
        invoke(hit, "onMouseScroll", new Class<?>[]{int.class}, deltaY);
        return true;
    }

    /* =========================
     * Dirty helpers
     * ========================= */

    /** True if any toggle reports isDirty() == true; if method is missing, assume not dirty. */
    public static boolean anyDirty(List<?> toggles) {
        for (Object t : toggles) {
            Boolean d = (Boolean) invoke(t, "isDirty", null);
            if (Boolean.TRUE.equals(d)) return true;
        }
        return false;
    }

    /** Call clearDirty() on toggles that have it. */
    public static void clearDirty(List<?> toggles) {
        for (Object t : toggles) {
            invoke(t, "clearDirty", null);
        }
    }

    /* =========================
     * Internals (reflection + bounds)
     * ========================= */

    private static Object invoke(Object target, String method, Class<?>[] sig, Object... args) {
        if (target == null) return null;
        try {
            Method m = (sig == null) ? target.getClass().getMethod(method)
                                     : target.getClass().getMethod(method, sig);
            m.setAccessible(true);
            return (sig == null) ? m.invoke(target) : m.invoke(target, args);
        } catch (Throwable ignore) {
            return null;
        }
    }

    private static void setBounds(Object toggle, int x, int y, int w, int h) {
        invoke(toggle, "setBounds", new Class<?>[]{int.class, int.class, int.class, int.class}, x, y, w, h);
    }

    private static int preferredWidth(Object toggle, int height) {
        Object r = invoke(toggle, "getPreferredWidth", new Class<?>[]{int.class}, height);
        if (r instanceof Integer i) return i.intValue();
        return -1;
    }

    private static int[] bounds(Object toggle) {
        int x = asInt(invoke(toggle, "getX", null), 0);
        int y = asInt(invoke(toggle, "getY", null), 0);
        int w = asInt(invoke(toggle, "getW", null), 0);
        int h = asInt(invoke(toggle, "getH", null), 0);
        return new int[]{x, y, w, h};
    }

    private static Object hitTest(List<?> toggles, int mx, int my) {
        for (Object t : toggles) {
            int[] b = bounds(t);
            if (inside(mx, my, b[0], b[1], b[2], b[3])) return t;
        }
        return null;
    }

    private static boolean inside(int px, int py, int x, int y, int w, int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    private static int clamp(int v, int lo, int hi) {
        return (v < lo) ? lo : (v > hi) ? hi : v;
    }

    private static int asInt(Object o, int def) {
        return (o instanceof Integer i) ? i.intValue() : def;
    }
}
