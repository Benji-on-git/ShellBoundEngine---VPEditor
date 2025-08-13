package com.daddyzilla.sbengine.modules.viewport.vpcamera;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPWorldspace;
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanager;

public class CameraController {

    private final Camera cam;
    private final inputmanager input; // sbcore input façade

    // last known mouse position in screen pixels (kept in sync from input each frame)
    private int mouseSX = 0, mouseSY = 0;

    // tuning
    private float panSensitivity = 1.0f; // mouse: 1 screen px → 1/zoom world units
    private float minZoom = Camera.MIN_ZOOM;
    private float maxZoom = Camera.MAX_ZOOM;

    // keyboard zoom rate (linear delta per second)
    private float keyZoomRate = 0.8f;

    // keyboard pan speed in screen pixels per second (converted to world by 1/zoom)
    private float keyPanPixelsPerSecond = 800f;

    public CameraController(Camera cam, inputmanager input, int viewportW, int viewportH) {
        this.cam = cam;
        this.input = input;
        if (cam != null) cam.setViewportSize(viewportW, viewportH);
    }

    public CameraController(Camera cam) {
        this(cam, null, (int) cam.getViewportWidth(), (int) cam.getViewportHeight());
    }

    // Optional external setter (kept for compatibility; we also auto-sync from input each frame)
    public void setMousePosition(int sx, int sy) {
        this.mouseSX = sx;
        this.mouseSY = sy;
    }

    // Right/Middle drag pan: screen delta (px) -> world delta (units)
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

        // Anchor: world point under (mouseSX, mouseSY)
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
     * Per-frame update (new inputmanager version):
     *  - Sync mouse position from input (ms.PosX / ms.PosY)
     *  - Mouse wheel zoom (anchored at mouse)
     *  - RMB/MMB drag to pan using MoveX/MoveY
     *  - W/S zoom (center-anchored)
     *  - Arrow-key panning at constant screen speed (converted to world by 1/zoom)
     */
    public void update(float dtSeconds) {
        if (cam == null || input == null) return;

        // --- sync mouse position from input (if provided) ---
        float mx = input.value(inputmanager.MS.PosX);
        float my = input.value(inputmanager.MS.PosY);
        if (!Float.isNaN(mx) && !Float.isNaN(my)) {
            mouseSX = (int) mx;
            mouseSY = (int) my;
        }

        // --- mouse wheel zoom (anchor at cursor) ---
        float wheel = input.axis(inputmanager.MS.Wheel); // +up / -down (accum per frame)
        if (wheel != 0f) {
            // Map 1 wheel notch ~ 0.1 linear delta (tweakable)
            applyMouseZoom(wheel * 0.1f);
        }

        // --- mouse drag pan (RMB or MMB held) ---
        boolean panHeld = input.is(inputmanager.MS.RMB) || input.is(inputmanager.MS.MMB);
        if (panHeld) {
            float dx = input.axis(inputmanager.MS.MoveX);
            float dy = input.axis(inputmanager.MS.MoveY);
            if (dx != 0f || dy != 0f) {
                applyMousePan(dx, dy);
            }
        }

        // --- keyboard zoom (W/S) ---
        float zDelta = 0f;
        if (input.is(inputmanager.KB.W)) zDelta += keyZoomRate * dtSeconds; // zoom in
        if (input.is(inputmanager.KB.S)) zDelta -= keyZoomRate * dtSeconds; // zoom out
        if (zDelta != 0f) {
            zoomAtViewportCenter(zDelta);
        }

        // --- keyboard pan (arrows) ---
        float panPxX = 0f, panPxY = 0f;
        if (input.is(inputmanager.KB.LEFT))  panPxX += keyPanPixelsPerSecond;
        if (input.is(inputmanager.KB.RIGHT)) panPxX -= keyPanPixelsPerSecond;
        if (input.is(inputmanager.KB.UP))    panPxY += keyPanPixelsPerSecond;
        if (input.is(inputmanager.KB.DOWN))  panPxY -= keyPanPixelsPerSecond;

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
