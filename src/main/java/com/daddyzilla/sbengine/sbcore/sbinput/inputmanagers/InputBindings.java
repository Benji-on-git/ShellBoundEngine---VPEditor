package com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers;

import com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers.inputmanager;

/**
 * InputBindings — single place to configure default input mappings.
 *
 * This class ONLY defines bindings. No reads, no logic.
 * Your InputFacadeGlobal will consume these mappings.
 */
public final class InputBindings {

    private InputBindings() {}

    // ---- Context names ----
    public static final String CTX_VIEWPORT = "viewport";

    // ---- Canonical action names (viewport) ----
    public static final String VP_PLACE      = CTX_VIEWPORT + ".place";
    public static final String VP_PAN        = CTX_VIEWPORT + ".pan";
    public static final String VP_MMB        = CTX_VIEWPORT + ".mmb";

    public static final String VP_MOD_SHIFT  = CTX_VIEWPORT + ".mod.shift";
    public static final String VP_MOD_CTRL   = CTX_VIEWPORT + ".mod.ctrl";
    public static final String VP_MOD_ALT    = CTX_VIEWPORT + ".mod.alt";

    public static final String VP_CAM_LEFT   = CTX_VIEWPORT + ".cam.left";
    public static final String VP_CAM_RIGHT  = CTX_VIEWPORT + ".cam.right";
    public static final String VP_CAM_UP     = CTX_VIEWPORT + ".cam.up";
    public static final String VP_CAM_DOWN   = CTX_VIEWPORT + ".cam.down";

    public static final String VP_WHEEL      = CTX_VIEWPORT + ".wheel";
    public static final String VP_MOVEX      = CTX_VIEWPORT + ".moveX";
    public static final String VP_MOVEY      = CTX_VIEWPORT + ".moveY";

    /**
     * Configure default mappings for the viewport context.
     * Call once at startup, passing your single inputmanager instance.
     */
    public static void configureViewportDefaults(inputmanager in) {
        // enable context
        in.router().enableContext(CTX_VIEWPORT);

        // digital
        in.router().map(VP_PLACE).to(inputmanager.MS.LMB);
        in.router().map(VP_PAN).to(inputmanager.MS.RMB);
        in.router().map(VP_MMB).to(inputmanager.MS.MMB);

        in.router().map(VP_MOD_SHIFT).to(inputmanager.KB.SHIFT);
        in.router().map(VP_MOD_CTRL ).to(inputmanager.KB.CTRL);
        in.router().map(VP_MOD_ALT  ).to(inputmanager.KB.ALT);

        in.router().map(VP_CAM_LEFT ).to(inputmanager.KB.A, inputmanager.KB.LEFT);
        in.router().map(VP_CAM_RIGHT).to(inputmanager.KB.D, inputmanager.KB.RIGHT);
        in.router().map(VP_CAM_UP   ).to(inputmanager.KB.W, inputmanager.KB.UP);
        in.router().map(VP_CAM_DOWN ).to(inputmanager.KB.S, inputmanager.KB.DOWN);

        // axes
        in.router().mapAxis(VP_WHEEL).to(inputmanager.MS.Wheel);
        in.router().mapAxis(VP_MOVEX).to(inputmanager.MS.MoveX);
        in.router().mapAxis(VP_MOVEY).to(inputmanager.MS.MoveY);
    }

    // convenience
    public static void enableViewport(inputmanager in)  { in.router().enableContext(CTX_VIEWPORT); }
    public static void disableViewport(inputmanager in) { in.router().disableContext(CTX_VIEWPORT); }
}
