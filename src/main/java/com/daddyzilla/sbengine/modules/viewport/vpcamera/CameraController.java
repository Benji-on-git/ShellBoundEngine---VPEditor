package com.daddyzilla.sbengine.modules.viewport.vpcamera;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPWorldSpace;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputglobal.InputFacadeGlobal;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputBindings;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;

public class CameraController {

    private final Camera cam;
    private final InputFacadeGlobal in; // single read-facade

    // last known mouse position in screen pixels (kept in sync from input each frame)
    private int mouseSX = 0, mouseSY = 0;

    // ---- Tunables (single source of truth for speed/feel) ----
    private float panSensitivity = 1.0f;   // 1 screen px → 1/zoom world units
    private float minZoom = Camera.MIN_ZOOM;
    private float maxZoom = Camera.MAX_ZOOM;

    // Keyboard zoom rate (linear delta/second). Positive = zoom in, negative = out.
    private float keyZoomRate = 0.8f;

    // Keyboard pan speed in screen pixels per second (converted to world by 1/zoom)
    private float keyPanPixelsPerSecond = 800f;

    // NEW: Wheel → smooth zoom velocity (shared with keyboard)
    // Each wheel notch adds an impulse to zoomVelocity, which is applied & damped over time.
    // Increase wheelImpulsePerNotch for faster wheel zoom. (Start high per your request.)
    private float wheelImpulsePerNotch = 0.3f;  // ~20x what you had before; tweak 2.0–4.0
    private float wheelDampingPerSec   = 14.0f; // higher = snappier decay; 8–14 feels good
    private float zoomVelocity         = 0.0f;  // linear zoom delta per second (shared path)

    /** Preferred ctor: pass the global input facade. */
    public CameraController(Camera cam, InputFacadeGlobal in, int viewportW, int viewportH) {
        this.cam = cam;
        this.in  = in;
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

    // Right/Middle drag pan: screen delta (px) -> world delta (units)
    public boolean applyMousePan(float deltaScreenX, float deltaScreenY) {
        if (cam == null) return false;
        if (deltaScreenX == 0f && deltaScreenY == 0f) return false;

        float beforeX = cam.getX();
        float beforeY = cam.getY();

        float z = Math.max(1e-6f, cam.getZoom());
        cam.translate(-(deltaScreenX * panSensitivity) / z,
                      -(deltaScreenY * panSensitivity) / z);

        return (cam.getX() != beforeX) || (cam.getY() != beforeY);
    }

    /**
     * Zoom with anchoring (mouse or keyboard).
     * zoomDeltaLinear: small linear delta (positive=in, negative=out).
     * Smooth exponential mapping around 1.0.
     */
    public boolean applyMouseZoom(float zoomDeltaLinear) {
        if (cam == null || zoomDeltaLinear == 0f) return false;

        float beforeZoom = cam.getZoom();
        float beforeX = cam.getX();
        float beforeY = cam.getY();

        // Clamp per-application to avoid pathological jumps
        float d = Math.max(-0.5f, Math.min(0.5f, zoomDeltaLinear));

        // Gentle, monotonic exponential mapping (~6% per 0.1)
        float factor = (float) Math.pow(1.06, d * 10f);

        int vpW = (int) cam.getViewportWidth();
        int vpH = (int) cam.getViewportHeight();

        // Anchor: world point under (mouseSX, mouseSY)
        var before = VPWorldSpace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);

        float newZoom = beforeZoom * factor;
        if (newZoom < minZoom) newZoom = minZoom;
        if (newZoom > maxZoom) newZoom = maxZoom;

        if (newZoom == beforeZoom) return false;

        cam.setZoom(newZoom);

        var after = VPWorldSpace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);
        cam.setPosition(
            cam.getX() + (before.x - after.x),
            cam.getY() + (before.y - after.y)
        );

        return (cam.getZoom() != beforeZoom) || (cam.getX() != beforeX) || (cam.getY() != beforeY);
    }

    // Center-anchored zoom helper (used by integrated velocity path)
    private boolean zoomAtViewportCenter(float zoomDeltaLinear) {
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
     * Smooth zoom model:
     *  - Wheel notches add an impulse to zoomVelocity (fast, snappy).
     *  - Keyboard W/S add continuous velocity (same path), so feel is identical.
     *  - Velocity is applied each frame and exponentially damped.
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

        // --- RMB/MMB drag pan (note: MMB reserved for future toggle; no pan on MMB) ---
        if (in.isPanning() /* RMB only */) {
            float dx = in.dxScreen();
            float dy = in.dyScreen();
            if (dx != 0f || dy != 0f) {
                changed |= applyMousePan(dx, dy);
            }
        }

        // --- integrate zoom velocity from inputs ---
        // Wheel: +up/-down steps (already accumulated per frame in your InputManager)
        float wheelSteps = in.wheel(); // integer-ish, but float from facade
        if (wheelSteps != 0f) {
            zoomVelocity += wheelSteps * wheelImpulsePerNotch;
        }

        // Keyboard zoom (share same velocity path for identical smoothness)
        // NOTE: if you want W = zoom in, S = out, map bindings accordingly in InputBindings.
        float keyVel = 0f;
        if (in.actionDown(InputBindings.VP_ZOOM_IN))  keyVel += keyZoomRate;  // e.g., W
        if (in.actionDown(InputBindings.VP_ZOOM_OUT)) keyVel -= keyZoomRate;  // e.g., S
        zoomVelocity += keyVel; // same units as wheel impulses: linear delta/second

        // Apply velocity this frame (anchored at cursor if present else viewport center)
        if (zoomVelocity != 0f) {
            boolean hadMouse = in.hasMouse();
            boolean zChanged = hadMouse
                ? applyMouseZoom(zoomVelocity * dtSeconds)
                : zoomAtViewportCenter(zoomVelocity * dtSeconds);
            changed |= zChanged;

            // Exponential damping (continuous, frame-rate independent)
            float decay = (float) Math.exp(-wheelDampingPerSec * dtSeconds);
            zoomVelocity *= decay;

            // Snap to zero near rest to avoid micro-oscillation
            if (Math.abs(zoomVelocity) < 1e-4f) zoomVelocity = 0f;
        }

        // --- keyboard pan (arrows only) ---
        int kx = in.camX(); // LEFT/RIGHT
        int ky = in.camY(); // UP/DOWN
        if (kx != 0 || ky != 0) {
            float beforeX = cam.getX();
            float beforeY = cam.getY();

            float z = Math.max(1e-6f, cam.getZoom());
            float worldSpeed = (keyPanPixelsPerSecond * dtSeconds) / z;

            cam.translate(-kx * worldSpeed, -ky * worldSpeed);
            changed |= (cam.getX() != beforeX) || (cam.getY() != beforeY);
        }

        return changed;
    }

    // ---- knobs / future MMB speed toggle hooks ----
    public void setPanSensitivity(float s) { this.panSensitivity = Math.max(0f, s); }
    public void setZoomLimits(float min, float max) {
        if (min > 0 && max >= min) { this.minZoom = min; this.maxZoom = max; }
    }
    public void setKeyZoomRate(float ratePerSecond) { this.keyZoomRate = Math.max(0f, ratePerSecond); }
    public void setKeyPanPixelsPerSecond(float pxPerSec) { this.keyPanPixelsPerSecond = Math.max(0f, pxPerSec); }

    /** Increase/decrease wheel speed (affects both wheel & kb via the shared velocity). */
    public void setWheelImpulsePerNotch(float impulse) { this.wheelImpulsePerNotch = Math.max(0f, impulse); }
    public void setWheelDampingPerSec(float damping)   { this.wheelDampingPerSec   = Math.max(0f, damping); }

    // TODO(MMB speed toggle): call these from your MMB handler when you add it.
    public void boostSpeed(float factor) {
        setWheelImpulsePerNotch(wheelImpulsePerNotch * factor);
        setKeyPanPixelsPerSecond(keyPanPixelsPerSecond * factor);
        setKeyZoomRate(keyZoomRate * factor);
    }
    public void restoreSpeed(float factor) {
        setWheelImpulsePerNotch(wheelImpulsePerNotch / factor);
        setKeyPanPixelsPerSecond(keyPanPixelsPerSecond / factor);
        setKeyZoomRate(keyZoomRate / factor);
    }
}
