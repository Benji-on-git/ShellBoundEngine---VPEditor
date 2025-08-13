package com.daddyzilla.sbengine.modules.viewport.vpinput;

import com.daddyzilla.rig.RigCallbacks;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraController;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;

/**
 * RIG-driven mouse handler (no AWT).
 * - Right-button drag pans the camera
 * - Wheel zooms at cursor
 * - Exposes static getX()/getY() for legacy callers that referenced MouseInputHandler.getX()/getY()
 *   (instance calls still work, but they invoke the static values).
 */
public final class MouseInputHandler {

    private final EditorToolManager toolManager;
    private final CameraController  controller;

    // shared mouse state (static so both static & instance calls work)
    private static volatile int mouseX = 0;
    private static volatile int mouseY = 0;

    // drag/pan state
    private boolean rightDown = false;
    private int lastX, lastY;

    public MouseInputHandler(EditorToolManager tools, CameraController controller) {
        this.toolManager = tools;
        this.controller  = controller;
    }

    /** RIG -> Java mouse bridge. See RigCallbacks for type/button constants. */
    public void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos) {
        // update shared coords
        mouseX = x;
        mouseY = y;

        switch (type) {
            case RigCallbacks.MOVE: {
                if (rightDown) {
                    // pan by delta
                    float dx = x - lastX;
                    float dy = y - lastY;
                    controller.applyMousePan(dx, dy);
                }
                lastX = x;
                lastY = y;
                // TODO: forward to tools if/when your tools API is headless (no AWT MouseEvent)
                break;
            }

            case RigCallbacks.DOWN: {
                if (button == RigCallbacks.BUTTON_RIGHT) {
                    rightDown = true;
                    lastX = x;
                    lastY = y;
                } else {
                    // TODO: toolManager.onMousePressed(...) once tools no longer require AWT MouseEvent
                }
                break;
            }

            case RigCallbacks.UP: {
                if (button == RigCallbacks.BUTTON_RIGHT) {
                    rightDown = false;
                } else {
                    // TODO: toolManager.onMouseReleased(...)
                }
                break;
            }

            case RigCallbacks.WHEEL: {
                if (wheelDelta != 0) {
                    controller.setMousePosition(x, y);
                    controller.applyMouseZoom(wheelDelta * 0.10f); // adjust sensitivity as you like
                }
                break;
            }

            case RigCallbacks.DRAG: {
                // treat like MOVE; RIG may emit DRAG separately
                if (rightDown) {
                    float dx = x - lastX;
                    float dy = y - lastY;
                    controller.applyMousePan(dx, dy);
                }
                lastX = x;
                lastY = y;
                break;
            }

            case RigCallbacks.ENTER:
            case RigCallbacks.EXIT:
            default:
                // ignore for now
                break;
        }
    }

    /* ===== Legacy-friendly accessors ===== */

    /** Static accessor for callers using MouseInputHandler.getX(). */
    public static int getX() { return mouseX; }

    /** Static accessor for callers using MouseInputHandler.getY(). */
    public static int getY() { return mouseY; }

    /** Instance accessors (call the same shared state). */
    public int x() { return mouseX; }
    public int y() { return mouseY; }
}
