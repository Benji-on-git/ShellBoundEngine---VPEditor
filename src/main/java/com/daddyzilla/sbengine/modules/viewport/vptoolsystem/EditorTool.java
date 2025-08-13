package com.daddyzilla.sbengine.modules.viewport.vptoolsystem;

import com.daddyzilla.sbengine.modules.viewport.vpinput.KeyboardInputHandler;
import com.daddyzilla.sbengine.modules.viewport.vpinput.MouseInputHandler;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Headless editor tool contract (no AWT). */
public interface EditorTool {
    String getName();

    /** Called when the tool becomes active. */
    default void activate() {}

    /** Called when the tool is deactivated. */
    default void deactivate() {}

    /** Optional overlay rendering (gizmos, cursors, etc.). */
    default void renderOverlay(SBGraphics2D g) {}

    /** Keyboard + mouse input routed from EditorToolManager (RIG-backed). */
    default void onKey(KeyboardInputHandler e) {}

    default void onMousePressed (MouseInputHandler e) {}
    default void onMouseReleased(MouseInputHandler e) {}
    default void onMouseMoved   (MouseInputHandler e) {}
    default void onMouseDragged (MouseInputHandler e) {}
}
