package com.daddyzilla.sbengine.modules.viewport.vpcamera;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPWorldspace;
import com.daddyzilla.sbengine.sbcore.sbinput.inputglobal.InputFacadeGlobal;
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers.InputBindings;
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers.InputManager; // compatibility ctor

public class CameraController {

    private final Camera cam;
    private final InputFacadeGlobal in; // single read-facade

    // last known mouse position in screen pixels (kept in sync from input each frame)
    private int mouseSX = 0, mouseSY = 0;

    // tuning
    private float panSensitivity = 1.0f; // mouse: 1 screen px → 1/zoom world units
    private float minZoom = Camera.MIN_ZOOM;
    private float maxZoom = Camera.MAX_ZOOM;

    // keyboard zoom rate (linear delta per second; used for W/S)
    private float keyZoomRate = 0.8f;

    // keyboard pan speed in screen pixels per second (converted to world by 1/zoom)
    private float keyPanPixelsPerSecond = 800f;

    // Placeholder for future speed toggle (MMB). Currently always 1.0 (no effect).
    private float speedMultiplier = 1.0f; // TODO: cycle via MMB in a future pass.

    /** Preferred ctor: pass the global input facade. */
    public CameraController(Camera cam, InputFacadeGlobal in, int viewportW, int viewportH) {
        this.cam = cam;
        this.in = in;
        if (cam != null) cam.setViewportSize(viewportW, viewportH);
    }

    /** Back-compat ctor: wraps your inputmanager in a facade. */
    public CameraController(Camera cam, InputManager input, int viewportW, int viewportH) {
        this(cam, (input == null ? null : new InputFacadeGlobal(input)), viewportW, viewportH);
    }

    public CameraController(Camera cam) {
        this(cam, (InputFacadeGlobal) null, (int) cam.getViewportWidth(), (int) cam.getViewportHeight());
    }

    // Optional external setter (kept for compatibility; we also auto-sync from input each frame)
    public void setMousePosition(int sx, int sy) {
        this.mouseSX = sx;
        this.mouseSY = sy;
    }

    // Right-drag pan: screen delta (px) -> world delta (units)
    public boolean applyMousePan(float deltaScreenX, float deltaScreenY) {
        if (cam == null) return false;
        if (deltaScreenX == 0f && deltaScreenY == 0f) return false;

        float beforeX = cam.getX();
        float beforeY = cam.getY();

        float z = Math.max(1e-6f, cam.getZoom());
        cam.translate(-(deltaScreenX * panSensitivity * speedMultiplier) / z,
                      -(deltaScreenY * panSensitivity * speedMultiplier) / z);

        return (cam.getX() != beforeX) || (cam.getY() != beforeY);
    }

    /**
     * Zoom with anchoring (mouse or keyboard).
     * zoomDeltaLinear: wheel passes step*0.1f; keys pass small ± values.
     * Gentle exponential mapping. No deadzone (so tiny deltas still work).
     */
    public boolean applyMouseZoom(float zoomDeltaLinear) {
        if (cam == null || zoomDeltaLinear == 0f) return false;

        float beforeZoom = cam.getZoom();
        float beforeX = cam.getX();
        float beforeY = cam.getY();

        // Clamp per event to avoid huge jumps if events are coalesced
        float d = Math.max(-0.5f, Math.min(0.5f, zoomDeltaLinear));

        // Gentle, monotonic exponential mapping (~6% per 0.1)
        float factor = (float) Math.pow(1.06, d * 10f);

        int vpW = (int) cam.getViewportWidth();
        int vpH = (int) cam.getViewportHeight();

        // Anchor: world point under (mouseSX, mouseSY)
        var before = VPWorldspace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);

        float newZoom = beforeZoom * factor;
        if (newZoom < minZoom) newZoom = minZoom;
        if (newZoom > maxZoom) newZoom = maxZoom;

        if (newZoom == beforeZoom) {
            return false; // no change after clamping
        }

        cam.setZoom(newZoom);

        var after = VPWorldspace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);
        cam.setPosition(
            cam.getX() + (before.x - after.x),
            cam.getY() + (before.y - after.y)
        );

        return (cam.getZoom() != beforeZoom) || (cam.getX() != beforeX) || (cam.getY() != beforeY);
    }

    // Center-anchored zoom helper (used by keyboard W/S path)
    public boolean zoomAtViewportCenter(float zoomDeltaLinear) {
        int vpW = (int) cam.getViewportWidth();
        int vpH = (int) cam.getViewportHeight();
        setMousePosition(vpW / 2, vpH / 2);
        return applyMouseZoom(zoomDeltaLinear);
    }

    // API expected elsewhere
    public void updateViewportSize(int width, int height) {
        if (cam != null) cam.setViewportSize(width, height);
    }

    /**
     * Per-frame update using InputFacadeGlobal.
     * Returns true if the camera changed (so caller can mark the renderer dirty).
     *
     *  - Sync mouse position from facade (mouseX/mouseY)
     *  - Mouse wheel zoom (anchored at mouse)
     *  - RMB drag ONLY to pan using dxScreen/dyScreen
     *  - W/S keyboard zoom (center-anchored): W = out, S = in
     *  - Arrow-key panning at constant screen speed (converted to world by 1/zoom)
     */
    public boolean update(float dtSeconds) {
        if (cam == null || in == null) return false;
        boolean changed = false;

        // --- sync mouse position from facade (if provided) ---
        float mx = in.mouseX();
        float my = in.mouseY();
        if (!Float.isNaN(mx) && !Float.isNaN(my)) {
            int newSX = (int) mx;
            int newSY = (int) my;
            if (newSX != mouseSX || newSY != mouseSY) {
                mouseSX = newSX;
                mouseSY = newSY;
            }
        }

        // --- mouse wheel zoom (anchor at cursor) ---
        float wheel = in.wheel(); // +up / -down (accum per frame)
        if (wheel != 0f) {
            // Map 1 wheel notch ~ 0.1 linear delta (tweakable)
            changed |= applyMouseZoom(wheel * 0.1f);
        }

        // --- mouse drag pan: ONLY if RMB is held (MMB no longer pans) ---
        if (in.isPanning()) {
            float dx = in.dxScreen();
            float dy = in.dyScreen();
            if (dx != 0f || dy != 0f) {
                changed |= applyMousePan(dx, dy);
            }
        }

        // --- keyboard zoom (bindings: S=in, W=out) ---
        float zDelta = 0f;
        if (in.actionDown(InputBindings.VP_ZOOM_IN))  zDelta += keyZoomRate * dtSeconds;  // S
        if (in.actionDown(InputBindings.VP_ZOOM_OUT)) zDelta -= keyZoomRate * dtSeconds;  // W
        if (zDelta != 0f) {
            changed |= zoomAtViewportCenter(zDelta);
        }

        // --- keyboard pan (arrows only) ---
        int kx = in.camX(); // resolves LEFT/RIGHT via bindings
        int ky = in.camY(); // resolves UP/DOWN via bindings
        if (kx != 0 || ky != 0) {
            float beforeX = cam.getX();
            float beforeY = cam.getY();

            float z = Math.max(1e-6f, cam.getZoom());
            float worldSpeed = (keyPanPixelsPerSecond * speedMultiplier * (float) dtSeconds) / z;

            // Move camera opposite to arrow vector (so view pans in arrow direction)
            cam.translate(-kx * worldSpeed, -ky * worldSpeed);

            if (cam.getX() != beforeX || cam.getY() != beforeY) changed = true;
        }

        return changed;
    }

    // Placeholder hooks for future MMB speed toggles
    /** Called on MMB click (stub). */
    public void onMiddleClick() {
        // TODO: cycle speedMultiplier &/or adjust panSensitivity/keyZoomRate.
        // e.g., speedMultiplier = (speedMultiplier == 1.0f ? 1.75f : 1.0f);
    }

    /** Optional: discrete up/down speed steps (stub). */
    public void adjustSpeed(int direction) {
        // TODO: direction > 0 -> faster, < 0 -> slower.
    }

    // knobs
    public void setPanSensitivity(float s) { this.panSensitivity = Math.max(0f, s); }
    public void setZoomLimits(float min, float max) {
        if (min > 0 && max >= min) { this.minZoom = min; this.maxZoom = max; }
    }
    public void setKeyZoomRate(float ratePerSecond) { this.keyZoomRate = Math.max(0f, ratePerSecond); }
    public void setKeyPanPixelsPerSecond(float pxPerSec) { this.keyPanPixelsPerSecond = Math.max(0f, pxPerSec); }
}
