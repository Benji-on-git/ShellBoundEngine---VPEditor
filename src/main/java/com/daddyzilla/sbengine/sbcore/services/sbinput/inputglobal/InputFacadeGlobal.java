package com.daddyzilla.sbengine.sbcore.services.sbinput.inputglobal;

import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputBindings;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;

/**
 * InputFacadeGlobal — semantic, read-only facade for engine-wide input.
 *
 * - Uses your single inputmanager instance (the source of truth for KBLib/MSLib).
 * - Reads actions defined in InputBindings (no mappings live here).
 * - Keeps context ("viewport" by default) configurable for reuse.
 *
 * Usage:
 *   InputBindings.configureViewportDefaults(input); // once at startup
 *   InputFacadeGlobal inG = new InputFacadeGlobal(input); // default context = "viewport"
 *   if (inG.isPanning()) { ... }
 *   float wheel = inG.wheel();
 */
public final class InputFacadeGlobal {

    private final InputManager in;
    private String ctx = InputBindings.CTX_VIEWPORT; // default context

    public InputFacadeGlobal(InputManager in) {
        if (in == null) throw new IllegalArgumentException("inputmanager cannot be null");
        this.in = in;
    }

    /* --------------------------------
     * Context control (enable/disable)
     * -------------------------------- */
    /** Change active context name (e.g., "viewport", "gizmo", etc.). */
    public InputFacadeGlobal setContext(String contextName) {
        if (contextName != null && !contextName.isEmpty()) this.ctx = contextName;
        return this;
    }

    /** Enable current context on the router (does not remap). */
    public void enableContext() { in.router().enableContext(ctx); }

    /** Disable current context on the router (does not unmap). */
    public void disableContext() { in.router().disableContext(ctx); }

    /** Returns the current context string. */
    public String context() { return ctx; }

    /* ---------------------------
     * Viewport semantic helpers
     * --------------------------- */
    // Buttons / digital
    public boolean isPlacing() { return actionDown(InputBindings.VP_PLACE); }
    public boolean isPanning() { return actionDown(InputBindings.VP_PAN); }
    public boolean isMMB()     { return actionDown(InputBindings.VP_MMB); }

    public boolean shift()     { return actionDown(InputBindings.VP_MOD_SHIFT); }
    public boolean ctrl()      { return actionDown(InputBindings.VP_MOD_CTRL); }
    public boolean alt()       { return actionDown(InputBindings.VP_MOD_ALT); }

    // Edges (if needed by tools/UI)
    public boolean placePressed()  { return actionPressed(InputBindings.VP_PLACE); }
    public boolean placeReleased() { return actionReleased(InputBindings.VP_PLACE); }
    public boolean panPressed()    { return actionPressed(InputBindings.VP_PAN); }
    public boolean panReleased()   { return actionReleased(InputBindings.VP_PAN); }

    // Screen-space axes (per-frame accumulators from MSLib via inputmanager)
    public float dxScreen() { return axisOf(InputBindings.VP_MOVEX); }
    public float dyScreen() { return axisOf(InputBindings.VP_MOVEY); }

    // Wheel (+up/-down)
    public float wheel()    { return axisOf(InputBindings.VP_WHEEL); }

    // Absolute mouse position (Float.NaN if unknown)
    public float mouseX()   { return in.value(InputManager.MS.PosX); }
    public float mouseY()   { return in.value(InputManager.MS.PosY); }
    public boolean hasMouse() { return !(Float.isNaN(mouseX()) || Float.isNaN(mouseY())); }

    // Keyboard camera vector (-1..+1 each axis)
    public int camX() {
        int x = 0;
        if (actionDown(InputBindings.VP_CAM_LEFT))  x -= 1;
        if (actionDown(InputBindings.VP_CAM_RIGHT)) x += 1;
        return x;
    }
    public int camY() {
        int y = 0;
        if (actionDown(InputBindings.VP_CAM_UP))    y -= 1;
        if (actionDown(InputBindings.VP_CAM_DOWN))  y += 1;
        return y;
    }

    /* -----------------------
     * Generic read utilities
     * ----------------------- */
    public boolean actionDown(String action)    { return in.router().action(action).isDown(); }
    public boolean actionPressed(String action) { return in.router().action(action).wasPressed(); }
    public boolean actionReleased(String action){ return in.router().action(action).wasReleased(); }
    public float   axisOf(String action)        { return in.router().action(action).axis(); }

    /* -------------
     * Frame hooks
     * ------------- */
    /** Forwarders in case you want to centralize begin/end through the facade. */
    public void beginFrame() { in.beginFrame(); }
    public void endFrame()   { in.endFrame(); }

    /** Direct access if absolutely needed (still single source of truth). */
    public InputManager raw() { return in; }
}
