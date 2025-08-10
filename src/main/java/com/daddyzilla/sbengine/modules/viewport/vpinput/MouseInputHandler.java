package com.daddyzilla.sbengine.modules.viewport.vpinput;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraController;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;

import java.awt.event.*;

/**
 * Handles mouse input for viewport interaction including panning and tool actions.
 * Redraw policy (full vs dirty-rect) is handled automatically inside SB2DCanvas via ViewportRedrawer.
 */
public class MouseInputHandler implements MouseListener, MouseMotionListener, MouseWheelListener {

    private final EditorToolManager toolManager;
    private final CameraController controller;

    private boolean rightMouseDragging = false;
    private int lastMouseX;
    private int lastMouseY;

    public MouseInputHandler(EditorToolManager toolManager, CameraController controller) {
        this.toolManager = toolManager;
        this.controller = controller;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) {  // Right-click pan start
            rightMouseDragging = true;
            lastMouseX = e.getX();
            lastMouseY = e.getY();
        } else {
            toolManager.onMousePressed(e);
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) {
            rightMouseDragging = false;
        } else {
            toolManager.onMouseReleased(e);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (rightMouseDragging) {
            int currentX = e.getX();
            int currentY = e.getY();
            float deltaX = currentX - lastMouseX;
            float deltaY = currentY - lastMouseY;

            controller.applyMousePan(deltaX, deltaY);

            lastMouseX = currentX;
            lastMouseY = currentY;
        } else {
            toolManager.onMouseDragged(e);
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        toolManager.onMouseMoved(e);
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        float step = (float) -e.getPreciseWheelRotation();
        float zoomFactor = step * 0.1f;
        if (zoomFactor != 0f) {
            controller.setMousePosition(e.getX(), e.getY());
            controller.applyMouseZoom(zoomFactor);
        }
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
