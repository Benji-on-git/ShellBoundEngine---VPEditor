package com.daddyzilla.sbengine.modules.viewport.vptoolsystem;

import java.awt.event.MouseEvent;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBGraphics2D;

public interface EditorTool {
    String getName();                 // Name shown in UI
    void activate();                  // Called when tool is selected
    void deactivate();                // Called when tool is deselected

    // AWT-free overlay rendering
    void renderOverlay(SBGraphics2D g);

    // Input (kept as AWT for now; we'll replace later)
    void onMousePressed(MouseEvent e);
    void onMouseReleased(MouseEvent e);
    void onMouseMoved(MouseEvent e);
    void onMouseDragged(MouseEvent e);
}
