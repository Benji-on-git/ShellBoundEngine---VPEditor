package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcore.Renderer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;

/**
 * RIG/SBEngine version of the old Swing toolbar.
 *
 * - No AWT/Swing UI.
 * - Applies grid/axis/snap/interpolation settings directly to SB2DCanvas + VPManager.
 * - Keeps the old API surface so other files still compile during migration.
 *
 * NOTE: build() now returns null on purpose. In the RIG path there is no Swing toolbar.
 *       Remove old Swing shells (VPEditorFrame, etc.) once you’ve migrated everything.
 */
public final class VPViewportButtons {

    private final VPManager vp;

    public VPViewportButtons(VPManager vp) {
        this.vp = vp;
        // Apply sane defaults (what the old toolbar did at startup)
        enableGrid(true);
        enableAxis(true);
        setPixelSnapping(isPixelSnappingInitiallyOn());
        setInterpolation(currentInterpolationMode()); // keep whatever canvas reports
    }

    /**
     * Compatibility stub: in RIG/SB mode there is no Swing toolbar.
     * This returns null intentionally to keep compilation working while you migrate callers.
     */
    @SuppressWarnings("exports")
    public javax.swing.JToolBar build() {
        System.err.println("[VPViewportButtons] build() called in SB/RIG mode; returning null (no Swing UI).");
        return null;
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

    /** Toggle pixel-perfect snapping on the SB2DCanvas. */
    public void setPixelSnapping(boolean on) {
        withCanvas(c -> {
            c.setPixelSnappingEnabled(on);
            c.markDirty();
        });
    }

    /** Set interpolation/scaling quality. */
    public void setInterpolation(SB2DCanvas.InterpolationMode mode) {
        if (mode == null) return;
        withCanvas(c -> {
            c.setInterpolationMode(mode);
            c.markDirty();
        });
    }

    /* ---------------- Helpers ---------------- */

    private boolean isPixelSnappingInitiallyOn() {
        Renderer r = vp.getRenderer();
        if (r instanceof SB2DCanvas c) return c.isPixelSnappingEnabled();
        return false;
    }

    private SB2DCanvas.InterpolationMode currentInterpolationMode() {
        Renderer r = vp.getRenderer();
        if (r instanceof SB2DCanvas c) return c.getInterpolationMode();
        return SB2DCanvas.InterpolationMode.NEAREST;
    }

    private void withCanvas(java.util.function.Consumer<SB2DCanvas> fn) {
        Renderer r = vp.getRenderer();
        if (r instanceof SB2DCanvas c) {
            fn.accept(c);
        }
    }

    private void markDirty() {
        withCanvas(SB2DCanvas::markDirty);
    }

    /* Optional: string label if you need to show text in a custom RIG overlay */
    public static String labelFor(SB2DCanvas.InterpolationMode mode) {
        return switch (mode) {
            case NEAREST  -> "Nearest";
            case BILINEAR -> "Bilinear";
            case BICUBIC  -> "Bicubic";
            case LANCZOS  -> "Lanczos";
        };
    }
}
