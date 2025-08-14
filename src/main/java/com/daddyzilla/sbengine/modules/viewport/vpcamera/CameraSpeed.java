package com.daddyzilla.sbengine.modules.viewport.vpcamera;

/**
 * CameraSpeed — central place for camera speed profiles.
 * Affects BOTH keyboard zoom and mouse-wheel zoom (via the same linear rate),
 * and keyboard pan speed. Mouse wheel "impulse seconds" are left unchanged
 * (so scaling the zoom rate scales wheel amplitude automatically).
 *
 * Modes:
 *   SLOW   (0.5x)
 *   NORMAL (1.0x)
 *   FAST   (2.0x)
 *
 * You can adjust multipliers or add more modes if needed.
 */
public final class CameraSpeed {

    public enum Mode { SLOW, NORMAL, FAST }

    private Mode mode = Mode.NORMAL;

    // Per-mode zoom multipliers
    private float zoomMulSlow   = 0.5f;
    private float zoomMulNormal = 1.0f;
    private float zoomMulFast   = 2.0f;

    // Per-mode pan multipliers
    private float panMulSlow    = 0.5f;
    private float panMulNormal  = 1.0f;
    private float panMulFast    = 2.0f;

    public CameraSpeed() {}

    // ---- Mode control ----
    public Mode mode() { return mode; }
    public CameraSpeed setMode(Mode m) { if (m != null) this.mode = m; return this; }
    /** Cycle SLOW -> NORMAL -> FAST -> SLOW ... */
    public CameraSpeed cycle() {
        switch (mode) {
            case SLOW:   mode = Mode.NORMAL; break;
            case NORMAL: mode = Mode.FAST;   break;
            case FAST:   mode = Mode.SLOW;   break;
        }
        return this;
    }

    // ---- Effective parameters (apply to base values) ----
    /** Multiply base keyboard/wheel linear zoom rate (units per second). */
    public float zoomRate(float baseRatePerSecond) {
        return baseRatePerSecond * currentZoomMul();
    }
    /** Multiply base keyboard pan speed in screen pixels per second. */
    public float panPixelsPerSecond(float basePxPerSec) {
        return basePxPerSec * currentPanMul();
    }
    /**
     * Wheel impulse "seconds" are left as-is so the *rate* scaling controls amplitude.
     * Change if you want different behavior.
     */
    public float wheelImpulseSeconds(float baseSeconds) {
        return baseSeconds;
    }

    // ---- Tuning API (optional) ----
    public CameraSpeed setZoomMultipliers(float slow, float normal, float fast) {
        if (slow > 0)   zoomMulSlow   = slow;
        if (normal > 0) zoomMulNormal = normal;
        if (fast > 0)   zoomMulFast   = fast;
        return this;
    }
    public CameraSpeed setPanMultipliers(float slow, float normal, float fast) {
        if (slow > 0)   panMulSlow   = slow;
        if (normal > 0) panMulNormal = normal;
        if (fast > 0)   panMulFast   = fast;
        return this;
    }

    // ---- helpers ----
    private float currentZoomMul() {
        switch (mode) {
            case SLOW:   return zoomMulSlow;
            case FAST:   return zoomMulFast;
            default:     return zoomMulNormal;
        }
    }
    private float currentPanMul() {
        switch (mode) {
            case SLOW:   return panMulSlow;
            case FAST:   return panMulFast;
            default:     return panMulNormal;
        }
    }
}
