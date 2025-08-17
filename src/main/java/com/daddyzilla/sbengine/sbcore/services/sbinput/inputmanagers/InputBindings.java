package com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers;

public final class InputBindings {
    private InputBindings() {}

    public static final String CTX_VIEWPORT = "viewport";

    // digital actions
    public static final String VP_PLACE      = CTX_VIEWPORT + ".place";
    public static final String VP_PAN        = CTX_VIEWPORT + ".pan";
    public static final String VP_MMB        = CTX_VIEWPORT + ".mmb";

    public static final String VP_MOD_SHIFT  = CTX_VIEWPORT + ".mod.shift";
    public static final String VP_MOD_CTRL   = CTX_VIEWPORT + ".mod.ctrl";
    public static final String VP_MOD_ALT    = CTX_VIEWPORT + ".mod.alt";

    // arrow-key camera pan (no WASD here)
    public static final String VP_CAM_LEFT   = CTX_VIEWPORT + ".cam.left";
    public static final String VP_CAM_RIGHT  = CTX_VIEWPORT + ".cam.right";
    public static final String VP_CAM_UP     = CTX_VIEWPORT + ".cam.up";
    public static final String VP_CAM_DOWN   = CTX_VIEWPORT + ".cam.down";

    // keyboard zoom actions
    public static final String VP_ZOOM_IN    = CTX_VIEWPORT + ".zoomIn";   // NOW: W
    public static final String VP_ZOOM_OUT   = CTX_VIEWPORT + ".zoomOut";  // NOW: S

    // axes
    public static final String VP_WHEEL      = CTX_VIEWPORT + ".wheel";
    public static final String VP_MOVEX      = CTX_VIEWPORT + ".moveX";
    public static final String VP_MOVEY      = CTX_VIEWPORT + ".moveY";

    public static void configureViewportDefaults(InputManager in) {
        in.router().enableContext(CTX_VIEWPORT);

        // mouse buttons
        in.router().map(VP_PLACE).to(InputManager.MS.LMB);
        in.router().map(VP_PAN)  .to(InputManager.MS.RMB);
        in.router().map(VP_MMB)  .to(InputManager.MS.MMB);

        // modifiers
        in.router().map(VP_MOD_SHIFT).to(InputManager.KB.SHIFT);
        in.router().map(VP_MOD_CTRL ).to(InputManager.KB.CTRL);
        in.router().map(VP_MOD_ALT  ).to(InputManager.KB.ALT);

        // arrow keys -> camera pan
        in.router().map(VP_CAM_LEFT) .to(InputManager.KB.LEFT);
        in.router().map(VP_CAM_RIGHT).to(InputManager.KB.RIGHT);
        in.router().map(VP_CAM_UP)   .to(InputManager.KB.UP);
        in.router().map(VP_CAM_DOWN) .to(InputManager.KB.DOWN);

        // === swapped: W zooms IN, S zooms OUT ===
        in.router().map(VP_ZOOM_IN) .to(InputManager.KB.W); // W = in
        in.router().map(VP_ZOOM_OUT).to(InputManager.KB.S); // S = out

        // axes
        in.router().mapAxis(VP_WHEEL).to(InputManager.MS.Wheel);
        in.router().mapAxis(VP_MOVEX).to(InputManager.MS.MoveX);
        in.router().mapAxis(VP_MOVEY).to(InputManager.MS.MoveY);
    }

    public static void enableViewport(InputManager in)  { in.router().enableContext(CTX_VIEWPORT); }
    public static void disableViewport(InputManager in) { in.router().disableContext(CTX_VIEWPORT); }
}
