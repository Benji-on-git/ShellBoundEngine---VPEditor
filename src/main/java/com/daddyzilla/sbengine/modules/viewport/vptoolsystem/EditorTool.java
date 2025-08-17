package com.daddyzilla.sbengine.modules.viewport.vptoolsystem;

import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Headless editor tool contract (no AWT). */
public interface EditorTool {
    String getName();

    /** Called when the tool becomes active. */
    default void activate() {}

    /** Called when the tool is deactivated. */
    default void deactivate() {}

    /** Optional overlay rendering (gizmos, cursors, etc.). */
    default void renderOverlay(SBGraphics2D g) {}

    /* ========= New input path (sbcore inputmanager) =========
       Tools can query:
         - input.is(inputmanager.MS.LMB), input.justPressed(...), input.axis(inputmanager.MS.Wheel)
         - input.value(inputmanager.MS.PosX / PosY) for cursor
         - keyboard via input.is(inputmanager.KB.W), etc.
       You can also use input.router().action("...") if you’ve mapped actions.
    */
    default void onKey(InputManager input) {}

    default void onMousePressed (InputManager input) {}
    default void onMouseReleased(InputManager input) {}
    default void onMouseMoved   (InputManager input) {}
    default void onMouseDragged (InputManager input) {}

    /** Optional per-frame update for continuous behavior. */
    default void update(InputManager input, float dtSeconds) {}
}
