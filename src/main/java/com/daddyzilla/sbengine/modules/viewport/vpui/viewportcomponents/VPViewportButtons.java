package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;

/**
 * RIG/SBEngine version of the old Swing toolbar.
 *
 * - No AWT/Swing UI.
 * - Applies grid/axis/snap/interpolation settings directly to SB2DCanvas + VPManager.
 * - Keeps callers compiling even if SB2DCanvas doesn't expose pixel-snapping/interpolation yet.
 */
public final class VPViewportButtons {

    private final VPManager vp;

    // Fallbacks when SB2DCanvas doesn't expose the knobs yet
    private boolean pixelSnapFallback = false;
    private String  interpNameFallback = "NEAREST"; // NEAREST/BILINEAR/BICUBIC/LANCZOS

    public VPViewportButtons(VPManager vp) {
        this.vp = vp;

        // Apply sane defaults (what the old toolbar did at startup)
        enableGrid(true);
        enableAxis(true);
        setPixelSnapping(isPixelSnappingInitiallyOn());
        setInterpolationName(currentInterpolationName()); // keep whatever canvas reports
    }

    /* ---------------- Settings operations (call from your RIG UI or keybinds) ---------------- */

    /** Toggle grid visibility. */
    public void enableGrid(boolean on) {
        vp.getGridSettings().enabled = on;
        markDirty();
    }

    /** Toggle axis visibility. */
    public void enableAxis(boolean on) {
        vp.getGridSettings().showAxis = on;
        markDirty();
    }

    /** Toggle pixel-perfect snapping on the SB2DCanvas (if supported). */
    public void setPixelSnapping(boolean on) {
        SB2DCanvas c = canvas();
        pixelSnapFallback = on; // remember even if canvas doesn't have the method
        if (c != null) {
            try {
                c.getClass().getMethod("setPixelSnappingEnabled", boolean.class).invoke(c, on);
            } catch (Throwable ignored) {
                // knob not available yet; best-effort
            }
            c.markDirty();
        }
    }

    /**
     * Set interpolation/scaling quality by name.
     * Accepted names: NEAREST, BILINEAR, BICUBIC, LANCZOS
     */
    public void setInterpolationName(String modeName) {
        if (modeName == null) return;
        String name = modeName.toUpperCase();
        interpNameFallback = name; // remember even if canvas doesn't have the enum/method

        SB2DCanvas c = canvas();
        if (c == null) return;

        try {
            // Look for inner enum SB2DCanvas$InterpolationMode
            Class<?> enumClass = null;
            for (Class<?> nested : c.getClass().getDeclaredClasses()) {
                if ("InterpolationMode".equals(nested.getSimpleName()) && nested.isEnum()) {
                    enumClass = nested; break;
                }
            }
            if (enumClass != null) {
                Object enumConstant = null;
                for (Object ec : enumClass.getEnumConstants()) {
                    if (ec.toString().equalsIgnoreCase(name)) { enumConstant = ec; break; }
                }
                if (enumConstant != null) {
                    c.getClass().getMethod("setInterpolationMode", enumClass).invoke(c, enumConstant);
                }
            }
        } catch (Throwable ignored) {
            // knob not available yet; best-effort
        }

        c.markDirty();
    }

    /* ---------------- Helpers ---------------- */

    private boolean isPixelSnappingInitiallyOn() {
        SB2DCanvas c = canvas();
        if (c != null) {
            try {
                Object r = c.getClass().getMethod("isPixelSnappingEnabled").invoke(c);
                if (r instanceof Boolean b) return b;
            } catch (Throwable ignored) {}
        }
        return pixelSnapFallback;
    }

    /** Returns current interpolation as a stable string (even if canvas doesn't expose it). */
    private String currentInterpolationName() {
        SB2DCanvas c = canvas();
        if (c != null) {
            try {
                Object r = c.getClass().getMethod("getInterpolationMode").invoke(c);
                if (r != null) return r.toString();
            } catch (Throwable ignored) {}
        }
        return interpNameFallback;
    }

    private SB2DCanvas canvas() {
        // VPManager#getRenderer returns SB2DCanvas in your current code
        return vp.getRenderer();
    }

    private void markDirty() {
        SB2DCanvas c = canvas();
        if (c != null) c.markDirty();
    }

    /* Optional: string label if you need to show text in a custom RIG overlay */
    public static String labelFor(String modeName) {
        if (modeName == null) return "Nearest";
        return switch (modeName.toUpperCase()) {
            case "NEAREST"  -> "Nearest";
            case "BILINEAR" -> "Bilinear";
            case "BICUBIC"  -> "Bicubic";
            case "LANCZOS"  -> "Lanczos";
            default         -> modeName;
        };
    }
}
