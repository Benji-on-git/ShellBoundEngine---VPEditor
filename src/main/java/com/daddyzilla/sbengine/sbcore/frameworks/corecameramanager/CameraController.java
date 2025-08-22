/**
 * ============================================================
 *  SBEngine – CameraController
 * ============================================================
 *  Layer: Frameworks / CoreCameraManager
 *
 *  Purpose
 *  -------
 *  Provides high-level camera manipulation logic driven by user
 *  input (mouse, keyboard, wheel). Wraps a {@link CoreCameraContract}
 *  and applies pan, zoom, and viewport updates with configurable
 *  sensitivity, damping, and limits.
 *
 *  What it does
 *  ------------
 *  • Tracks mouse screen-space coordinates and wheel deltas.
 *  • Applies panning via mouse-drag or keyboard inputs.
 *  • Applies zoom via wheel steps, keys, or mouse focus-point.
 *  • Smooths zoom velocity with exponential decay.
 *  • Updates camera viewport dimensions when resized.
 *  • Exposes tuning knobs for pan sensitivity, zoom limits,
 *    key speed, wheel impulse, and damping.
 *
 *  Input Integration
 *  -----------------
 *  • Consumes {@link InputFacadeGlobal} or {@link InputManager}
 *    for input state.
 *  • Uses {@link InputBindings} constants for key actions
 *    (zoom in/out, pan).
 *  • Supports both direct mouse focus zooming and viewport-center zooming.
 *
 *  When to use
 *  -----------
 *  Instantiate when a {@link CoreCameraContract} needs to be
 *  controlled interactively by input devices:
 *
 *    CameraController cc = new CameraController(cam, input, width, height);
 *    ...
 *    cc.update(dt); // apply pan/zoom each frame
 *
 *  Configuration
 *  -------------
 *  • {@link #setPanSensitivity(float)} – scale pan speed.
 *  • {@link #setZoomLimits(float, float)} – enforce min/max zoom.
 *  • {@link #setKeyZoomRate(float)} – control zoom speed from keys.
 *  • {@link #setKeyPanPixelsPerSecond(float)} – control pan speed from keys.
 *  • {@link #setWheelImpulsePerNotch(float)} – wheel zoom impulse.
 *  • {@link #setWheelDampingPerSec(float)} – zoom decay rate.
 *  • {@link #boostSpeed(float)} / {@link #restoreSpeed(float)} – temporary scaling.
 *
 *  Thread-safety
 *  -------------
 *  Designed for single-threaded use in the render/update loop.
 *  Not synchronized; external synchronization required if shared.
 *
 *  Rationale
 *  ---------
 *  Consolidates camera movement into a reusable controller,
 *  keeping input handling decoupled from rendering logic. Ensures
 *  consistent pan/zoom behavior across editor and runtime modules,
 *  with customizable performance and feel.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager;

import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputglobal.InputFacadeGlobal;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputBindings;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;

public class CameraController {

    private final CoreCameraContract cam;
    private final InputFacadeGlobal in;

    private int mouseSX = 0, mouseSY = 0;

    private float panSensitivity = 1.0f;
    private float minZoom = CoreCameraImpl.MIN_ZOOM;
    private float maxZoom = CoreCameraImpl.MAX_ZOOM;
    private float keyZoomRate = 0.8f;
    private float keyPanPixelsPerSecond = 800f;

    private float wheelImpulsePerNotch = 0.3f;
    private float wheelDampingPerSec = 14.0f;
    private float zoomVelocity = 0.0f;

    public CameraController(CoreCameraContract cam, InputFacadeGlobal in, int viewportW, int viewportH) {
        this.cam = cam;
        this.in = in;
        if (cam != null) cam.setViewportSize(viewportW, viewportH);
    }

    public CameraController(CoreCameraContract cam, InputManager input, int viewportW, int viewportH) {
        this(cam, (input == null ? null : new InputFacadeGlobal(input)), viewportW, viewportH);
    }

    public CameraController(CoreCameraContract cam) {
        this(cam, (InputFacadeGlobal) null, (int) cam.getViewportWidth(), (int) cam.getViewportHeight());
    }

    public void setMousePosition(int sx, int sy) {
        this.mouseSX = sx;
        this.mouseSY = sy;
    }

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

    public boolean applyMouseZoom(float zoomDeltaLinear) {
        if (cam == null || zoomDeltaLinear == 0f) return false;

        float beforeZoom = cam.getZoom();
        float beforeX = cam.getX();
        float beforeY = cam.getY();

        float d = Math.max(-0.5f, Math.min(0.5f, zoomDeltaLinear));
        float factor = (float) Math.pow(1.06, d * 10f);

        int vpW = (int) cam.getViewportWidth();
        int vpH = (int) cam.getViewportHeight();

        var before = CoreWorldSpace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);

        float newZoom = FrameworkUtils.safeZoom(beforeZoom * factor, minZoom, maxZoom);

        if (newZoom == beforeZoom) return false;

        cam.setZoom(newZoom);

        var after = CoreWorldSpace.screenToWorld(mouseSX, mouseSY, cam, vpW, vpH);
        cam.setPosition(
            cam.getX() + (before.x - after.x),
            cam.getY() + (before.y - after.y)
        );

        return (cam.getZoom() != beforeZoom) || (cam.getX() != beforeX) || (cam.getY() != beforeY);
    }

    private boolean zoomAtViewportCenter(float zoomDeltaLinear) {
        int vpW = (int) cam.getViewportWidth();
        int vpH = (int) cam.getViewportHeight();
        setMousePosition(vpW / 2, vpH / 2);
        return applyMouseZoom(zoomDeltaLinear);
    }

    public void updateViewportSize(int width, int height) {
        if (cam != null) cam.setViewportSize(width, height);
    }

    public boolean update(float dtSeconds) {
        if (cam == null || in == null) return false;
        boolean changed = false;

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

        if (in.isPanning()) {
            float dx = in.dxScreen();
            float dy = in.dyScreen();
            if (dx != 0f || dy != 0f) {
                changed |= applyMousePan(dx, dy);
            }
        }

        float wheelSteps = in.wheel();
        if (wheelSteps != 0f) {
            zoomVelocity += wheelSteps * wheelImpulsePerNotch;
        }

        float keyVel = 0f;
        if (in.actionDown(InputBindings.VP_ZOOM_IN))  keyVel += keyZoomRate;
        if (in.actionDown(InputBindings.VP_ZOOM_OUT)) keyVel -= keyZoomRate;
        zoomVelocity += keyVel;

        if (zoomVelocity != 0f) {
            boolean hadMouse = in.hasMouse();
            boolean zChanged = hadMouse
                ? applyMouseZoom(zoomVelocity * dtSeconds)
                : zoomAtViewportCenter(zoomVelocity * dtSeconds);
            changed |= zChanged;

            float decay = (float) Math.exp(-wheelDampingPerSec * dtSeconds);
            zoomVelocity *= decay;

            if (Math.abs(zoomVelocity) < 1e-4f) zoomVelocity = 0f;
        }

        int kx = in.camX();
        int ky = in.camY();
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

    public void setPanSensitivity(float s) { this.panSensitivity = Math.max(0f, s); }

    public void setZoomLimits(float min, float max) {
        if (min > 0 && max >= min) {
            this.minZoom = min;
            this.maxZoom = max;
        }
    }

    public void setKeyZoomRate(float ratePerSecond) {
        this.keyZoomRate = Math.max(0f, ratePerSecond);
    }

    public void setKeyPanPixelsPerSecond(float pxPerSec) {
        this.keyPanPixelsPerSecond = Math.max(0f, pxPerSec);
    }

    public void setWheelImpulsePerNotch(float impulse) {
        this.wheelImpulsePerNotch = Math.max(0f, impulse);
    }

    public void setWheelDampingPerSec(float damping) {
        this.wheelDampingPerSec = Math.max(0f, damping);
    }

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
