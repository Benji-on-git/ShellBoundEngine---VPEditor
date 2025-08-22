package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import static com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.layers.VPLayerPanel;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CameraController;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbtextrenderer.SBTextRenderer;

/**
 * Headless viewport panel (no Swing/AWT).
 * Host should:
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
    private static final ColorObject BG_FALLBACK   = ColorObject.argb(0xFF1E1E1E);
    private static final ColorObject FG_FALLBACK   = ColorObject.argb(0xFFB4B4B4);
    private static final ColorObject BORDER_FALLBK = ColorObject.argb(0xFF2E2E2E);

    // ---- Layers panel overlay ---------------------------------------------------

    private static final int UI_MARGIN = 8;
    private static final int LAYER_PANEL_W = 360;     // room for thumb + name + buttons
    private static final int LAYER_TEXT_SCALE = 2;    // used by the listener text

    private boolean showLayers = true;                // toggle overlay on/off
    private int panelX = UI_MARGIN;                   // overlay position (screen space)
    private int panelY = UI_MARGIN;

    private VPLayerPanel layerPanel;                  // the UI panel (draws into its own buffer)
    private SBRawImage   layerPanelImg;               // buffer for the panel drawing

    public VPViewportPanel(VPManager vpManager) {
        this.vpManager = vpManager;
        this.cameraController = vpManager.getCameraController();

        SB2DCanvas canvas;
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

        // Create the Layers panel with a tiny text bridge (render via SBTextRenderer).
        this.layerPanel = new VPLayerPanel(vpManager, LAYER_PANEL_W, 1, new VPLayerPanel.PanelListener() {
            @Override public void drawText(SBRawImage dst, int x, int y, String text, int argb) {
                SBGraphics2D gg = dst.createGraphics();
                SBTextRenderer.drawText(gg, text, x, y, LAYER_TEXT_SCALE, argb);
            }
            @Override public String  prompt(String title, String initial) { return initial; } // wire to host UI when ready
            @Override public boolean confirm(String message) { return true; }                 // wire to host UI when ready
            @Override public void    requestRepaint() { forceRenderNext = true; }
        });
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

        // Ensure our overlay buffer matches the new size
        ensureLayerPanelBuffer();

        // Ensure we render at least once with the new size
        forceRenderNext = true;
    }

    /** Returns true if a fresh render is recommended before draw (size change or engine dirty). */
    public boolean isDirty() {
        Boolean canvasDirty = reflectIsDirty(sbCanvas);
        return forceRenderNext || (canvasDirty != null && canvasDirty.booleanValue());
    }

    /** Toggle the visibility of the Layers panel overlay. */
    public void setShowLayers(boolean show) { this.showLayers = show; }
    public void toggleLayers() { this.showLayers = !this.showLayers; }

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
            // renderNow() replacement:
            sbCanvas.markDirty();
            sbCanvas.render(null);
            frame = sbCanvas.getFrame();
            if (frame == null) {
                drawFallback(target);
                return;
            }
            forceRenderNext = false; // we just rendered
        }

        // Render if anything dirtied since last time (or we requested it)
        if (forceRenderNext || isCanvasDirty(sbCanvas)) {
            // renderNow() replacement:
            sbCanvas.render(null);
            frame = sbCanvas.getFrame();
            if (frame == null) {
                drawFallback(target);
                return;
            }
            forceRenderNext = false;
        }

        // Composite viewport 1:1 into the target
        blit(frame, target, 0, 0);

        // ---- Overlay the Layers panel (top-left) --------------------------------
        if (showLayers) {
            ensureLayerPanelBuffer();

            // Only redraw the panel image when it reports dirty
            if (layerPanel.isDirty()) {
                layerPanel.draw(layerPanelImg);
            }

            // Blit the panel buffer onto the viewport frame
            blit(layerPanelImg, target, panelX, panelY);
        }
    }

    // ---- Helpers ----------------------------------------------------------------

    private static boolean isCanvasDirty(SB2DCanvas c) {
        Boolean d = reflectIsDirty(c);
        return d != null ? d.booleanValue() : true; // if canvas doesn't expose isDirty(), just render
    }

    private static Boolean reflectIsDirty(SB2DCanvas c) {
        if (c == null) return null;
        try {
            var m = c.getClass().getMethod("isDirty");
            Object r = m.invoke(c);
            return (r instanceof Boolean) ? (Boolean) r : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Ensure the layer panel buffer exists and matches the current viewport height. */
    private void ensureLayerPanelBuffer() {
        int ph = Math.max(1, height - UI_MARGIN * 2);
        int pw = Math.min(LAYER_PANEL_W, Math.max(120, width / 2)); // keep sane on small windows
        if (layerPanelImg == null || width(layerPanelImg) != pw || height(layerPanelImg) != ph) {
            layerPanelImg = new SBRawImage(pw, ph, 0x00000000); // transparent
            // When the buffer changes, force the panel to redraw
            forceRenderNext = true;
        }
        layerPanel.setSize(width(layerPanelImg), height(layerPanelImg));
    }

    // ---- Fallback (headless, no text) -------------------------------------------

    private void drawFallback(SBRawImage dst) {
        SBGraphics2D g = dst.createGraphics();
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
