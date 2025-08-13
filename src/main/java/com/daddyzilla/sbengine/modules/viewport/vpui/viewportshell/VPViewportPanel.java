package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraController;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.color.SBColor;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import static com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*; // width(), height(), blit(...)

/**
 * Headless viewport panel (no Swing/AWT).
 * Host (RIG) should:
 *  - call setSize(w,h) on window resize
 *  - each frame: call draw(backbuffer)
 * Inputs are expected to be handled by your central input layer and forwarded to VPManager.
 */
public final class VPViewportPanel {

    private final VPManager vpManager;
    private final CameraController cameraController;
    private final SB2DCanvas sbCanvas; // required renderer

    // panel size
    private int width;
    private int height;

    // render control
    private boolean forceRenderNext = true;

    // fallback colors (SBColor single source)
    private static final SBColor BG_FALLBACK   = SBColor.argb(0xFF1E1E1E);
    private static final SBColor FG_FALLBACK   = SBColor.argb(0xFFB4B4B4);
    private static final SBColor BORDER_FALLBK = SBColor.argb(0xFF2E2E2E);

    public VPViewportPanel(VPManager vpManager) {
        this.vpManager = vpManager;
        this.cameraController = vpManager.getCameraController();

        SB2DCanvas canvas = null;
        try {
            var r = vpManager.getRenderer();
            if (r instanceof SB2DCanvas c) {
                canvas = c;
            } else {
                throw new IllegalStateException("[VPViewportPanel] Renderer is not SB2DCanvas; cannot embed directly.");
            }
        } catch (Throwable t) {
            throw new IllegalStateException("[VPViewportPanel] Failed to access renderer", t);
        }
        this.sbCanvas = canvas;
    }

    /** Update viewport size. Host should call on window/backbuffer resize. */
    public void setSize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        if (w == this.width && h == this.height) return;
        this.width = w;
        this.height = h;

        // Tell the engine/camera about the new viewport
        cameraController.updateViewportSize(w, h);
        vpManager.onViewportResized(w, h);

        // Ensure we render at least once with the new size
        forceRenderNext = true;
    }

    /** Returns true if a fresh render is recommended before draw (size change or engine dirty). */
    public boolean isDirty() {
        return forceRenderNext || (sbCanvas != null && sbCanvas.isDirty());
    }

    /** Render viewport if needed and composite into the given target (1:1). */
    public void draw(SBRawImage target) {
        // keep our size in sync with target (if host didn't setSize explicitly)
        int tw = width(target), th = height(target);
        if (tw != width || th != height) {
            setSize(tw, th);
        }

        if (sbCanvas == null) {
            drawFallback(target);
            return;
        }

        // Make sure the SB2DCanvas framebuffer matches our panel size
        SBRawImage frame = sbCanvas.getFrame();
        if (frame == null || width(frame) != width || height(frame) != height) {
            vpManager.onViewportResized(width, height); // triggers sbCanvas.resize(...)
            sbCanvas.renderNow();                       // render a fresh frame at the new size
            frame = sbCanvas.getFrame();
            if (frame == null) {
                drawFallback(target);
                return;
            }
            forceRenderNext = false; // we just rendered
        }

        // Render if anything dirtied since last time (or we requested it)
        if (forceRenderNext || sbCanvas.isDirty()) {
            sbCanvas.renderNow();
            frame = sbCanvas.getFrame();
            if (frame == null) {
                drawFallback(target);
                return;
            }
            forceRenderNext = false;
        }

        // Composite 1:1 into the target
        blit(frame, target, 0, 0);
    }

    // ---- Fallback (headless, no text) -------------------------------------------

    private void drawFallback(SBRawImage dst) {
        SBGraphics2D g = new SBGraphics2D(dst);
        g.setColor(BG_FALLBACK.argb()).fillRect(0, 0, width(dst), height(dst));
        // simple “X” and border as a visual indicator
        int W = width(dst), H = height(dst);
        g.setColor(FG_FALLBACK.argb());
        g.drawLine(0,      0,      W - 1, H - 1);
        g.drawLine(W - 1,  0,      0,     H - 1);
        g.setColor(BORDER_FALLBK.argb());
        g.drawRect(0, 0, W, H);
    }
}
