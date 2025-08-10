package com.daddyzilla.sbengine.modules.viewport.vpcamera;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPWorldspace;
import com.daddyzilla.sbengine.modules.viewport.vpinput.InputManager;

public class CameraController {

    private final Camera cam;
    private final InputManager input; // used by update(dt) for W/S zoom + arrow panning

    // last mouse position in screen pixels (set by MouseInputHandler)
    private int mouseSX = 0, mouseSY = 0;

    // tuning
    private float panSensitivity = 1.0f; // mouse: 1 screen px → 1/zoom world units
    private float minZoom = Camera.MIN_ZOOM;
    private float maxZoom = Camera.MAX_ZOOM;

    // keyboard zoom rate (linear delta per second)
    private float keyZoomRate = 0.8f;

    // keyboard pan speed in screen pixels per second (converted to world by 1/zoom)
    private float keyPanPixelsPerSecond = 800f;

    public CameraController(Camera cam, InputManager input, int viewportW, int viewportH) {
        this.cam = cam;
        this.input = input;
        if (cam != null) cam.setViewportSize(viewportW, viewportH);
    }

    public CameraController(Camera cam) {
        this(cam, null, (int)cam.getViewportWidth(), (int)cam.getViewportHeight());
    }

    // Called by MouseInputHandler
    public void setMousePosition(int sx, int sy) {
        this.mouseSX = sx;
        this.mouseSY = sy;
    }

    // Right-drag pan: screen delta (px) -> world delta (units)
    public void applyMousePan(float deltaScreenX, float deltaScreenY) {
        if (cam == null) return;
        float z = Math.max(1e-6f, cam.getZoom());
        cam.translate(-(deltaScreenX * panSensitivity) / z,
                      -(deltaScreenY * panSensitivity) / z);
    }

    /**
     * Zoom with anchoring (mouse or keyboard).
     * zoomDeltaLinear: wheel passes step*0.1f; keys pass small ± values.
     * Gentle exponential mapping. No deadzone (so tiny deltas still work).
     */
    public void applyMouseZoom(float zoomDeltaLinear) {
        if (cam == null || zoomDeltaLinear == 0f) return;

        // Clamp per event to avoid huge jumps if events are coalesced
        float d = Math.max(-0.5f, Math.min(0.5f, zoomDeltaLinear));

        // Gentle, monotonic exponential mapping (~6% per 0.1)
        float factor = (float) Math.pow(1.06, d * 10f);

        int vpW = (int) cam.getViewportWidth();
        int vpH = (int) cam.getViewportHeight();

        // Anchor: world point under (mouseSX,mouseSY)
        var before = VPWorldspace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);

        float newZoom = cam.getZoom() * factor;
        if (newZoom < minZoom) newZoom = minZoom;
        if (newZoom > maxZoom) newZoom = maxZoom;
        cam.setZoom(newZoom);

        var after = VPWorldspace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);

        cam.setPosition(
            cam.getX() + (before.x - after.x),
            cam.getY() + (before.y - after.y)
        );
    }

    // Center-anchored zoom helper (used by keyboard path)
    public void zoomAtViewportCenter(float zoomDeltaLinear) {
        int vpW = (int) cam.getViewportWidth();
        int vpH = (int) cam.getViewportHeight();
        setMousePosition(vpW / 2, vpH / 2);
        applyMouseZoom(zoomDeltaLinear);
    }

    // API expected elsewhere
    public void updateViewportSize(int width, int height) {
        if (cam != null) cam.setViewportSize(width, height);
    }

    /**
     * Per-frame update:
     *  - W/S zoom (center-anchored)
     *  - Arrow-key panning at constant screen speed (converted to world by 1/zoom)
     */
    public void update(float dtSeconds) {
        if (cam == null || input == null) return;

        // --- keyboard zoom (W/S) ---
        float zDelta = 0f;
        if (input.isKeyDown("W")) zDelta += keyZoomRate * dtSeconds; // zoom in
        if (input.isKeyDown("S")) zDelta -= keyZoomRate * dtSeconds; // zoom out
        if (zDelta != 0f) {
            zoomAtViewportCenter(zDelta);
        }

        // --- keyboard pan (arrows) ---
        float panPxX = 0f, panPxY = 0f;
        if (input.isKeyDown("LEFT"))  panPxX += keyPanPixelsPerSecond;
        if (input.isKeyDown("RIGHT")) panPxX -= keyPanPixelsPerSecond;
        if (input.isKeyDown("UP"))    panPxY += keyPanPixelsPerSecond;
        if (input.isKeyDown("DOWN"))  panPxY -= keyPanPixelsPerSecond;

        if (panPxX != 0f || panPxY != 0f) {
            float z = Math.max(1e-6f, cam.getZoom());
            float dxWorld = (panPxX * dtSeconds) / z;
            float dyWorld = (panPxY * dtSeconds) / z;
            cam.translate(dxWorld, dyWorld);
        }
    }

    // knobs
    public void setPanSensitivity(float s) { this.panSensitivity = Math.max(0f, s); }
    public void setZoomLimits(float min, float max) {
        if (min > 0 && max >= min) { this.minZoom = min; this.maxZoom = max; }
    }
    public void setKeyZoomRate(float ratePerSecond) { this.keyZoomRate = Math.max(0f, ratePerSecond); }
    public void setKeyPanPixelsPerSecond(float pxPerSec) { this.keyPanPixelsPerSecond = Math.max(0f, pxPerSec); }
}
