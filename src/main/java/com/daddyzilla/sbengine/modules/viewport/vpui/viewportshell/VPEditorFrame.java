package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.layers.VPLayerPanel;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.color.SBColor;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import static com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*;

import java.util.Objects;

/**
 * Headless SBEngine editor shell (no Swing/AWT).
 * - Owns and lays out editor overlays (e.g., Layers panel)
 * - Draws overlays into a provided SBRawImage (your main backbuffer)
 * - Forwards mouse input to child panels
 *
 * Host (RIG) usage:
 *   VPEditorFrame editor = new VPEditorFrame(vpManager, rigBridge);
 *   editor.resize(windowW, windowH);
 *   // Per frame (after the viewport scene is rendered into backbuffer):
 *   editor.drawOverlays(backbuffer);
 *   // Input:
 *   editor.onMouseMove(x,y);
 *   editor.onMouseDown(x,y,button);
 *   editor.onMouseUp(x,y,button);
 *   editor.onMouseScroll(x,y,deltaY);
 */
public final class VPEditorFrame {

    // ====== layout/config ======
    private static final int PANEL_MARGIN     = 12;   // gap from window edges
    private static final int TOP_BAR_GAP      = 64;   // space for a future top bar; set 0 if not used
    private static final int MIN_PANEL_W      = 200;
    private static final int MAX_PANEL_W      = 480;
    private static final int DEFAULT_PANEL_W  = 320;

    // Overlays draw directly; keep transparent here (panel draws its own bg)
    private static final SBColor UI_BG        = SBColor.argb(0x00000000);

    // Optional debug outline for the panel bounds
    private static final boolean DEBUG_OVERLAY_DEFAULT = false;
    private static final SBColor DEBUG_OUTLINE = SBColor.argb(0x66FFAA00);

    private final VPManager vp;

    // Panels (headless)
    private final VPLayerPanel layersPanel;

    // Panel placement/size
    private boolean showLayers = true;
    private int layersX = PANEL_MARGIN;
    private int layersY = PANEL_MARGIN + TOP_BAR_GAP;
    private int layersW = DEFAULT_PANEL_W;
    private int layersH = 1; // set on resize

    // Cached panel backbuffer (drawn once; blitted every frame)
    private SBRawImage layersBuffer;

    // Editor area (window/backbuffer size)
    private int width, height;

    // Request panel redraw on resize / data changes
    private boolean forcePanelRedraw = true;

    // Debug toggle
    private boolean debugOverlay = DEBUG_OVERLAY_DEFAULT;

    // RIG text/dialog bridge (lets the panel prompt/confirm and draw text if needed)
    public interface RigBridge {
        void   drawText(SBRawImage dst, int x, int y, String text, int argb);
        String prompt(String title, String initial);
        boolean confirm(String message);
        void   requestRepaint();
    }

    private final RigBridge rig;

    public VPEditorFrame(VPManager vp, RigBridge rig) {
        this.vp  = Objects.requireNonNull(vp, "vp");
        this.rig = Objects.requireNonNull(rig, "rig");

        // Headless Layers panel with RIG bridge
        this.layersPanel = new VPLayerPanel(vp, layersW, layersH, new VPLayerPanel.PanelListener() {
            @Override public void   drawText(SBRawImage dst, int x, int y, String text, int argb) { rig.drawText(dst, x, y, text, argb); }
            @Override public String prompt(String title, String initial)                           { return rig.prompt(title, initial); }
            @Override public boolean confirm(String message)                                       { return rig.confirm(message); }
            @Override public void   requestRepaint()                                               { rig.requestRepaint(); }
        });

        // Boot convenience: center camera now (no Swing invokeLater)
        this.vp.centerCameraOnOrigin();
    }

    // ====== public API ===========================================================

    /** Resize the editor canvas; call when your window/backbuffer changes. */
    public void resize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        this.width  = w;
        this.height = h;

        // Make the panel track the viewport height (minus margins + optional top bar)
        int usableH = Math.max(1, h - (PANEL_MARGIN * 2) - TOP_BAR_GAP);
        this.layersH = usableH;

        // Keep panel width sane relative to window
        this.layersW = clamp(this.layersW, MIN_PANEL_W, Math.min(MAX_PANEL_W, Math.max(MIN_PANEL_W, w / 2)));

        ensureLayersBuffer();
        layersPanel.setSize(layersW, layersH);
        forcePanelRedraw = true;
    }

    /** Draw editor overlays into the given backbuffer (scene must already be drawn). */
    public void drawOverlays(SBRawImage backbuffer) {
        // Keep our size in sync with target if host forgot to call resize()
        int bw = width(backbuffer), bh = height(backbuffer);
        if (bw != width || bh != height) {
            resize(bw, bh);
        }

        // (Optional) set a transparent color if you want a backdrop before blitting panels
        SBGraphics2D g = new SBGraphics2D(backbuffer);
        g.setColor(UI_BG.argb());

        if (showLayers) {
            if (layersBuffer == null || width(layersBuffer) != layersW || height(layersBuffer) != layersH) {
                ensureLayersBuffer();
                layersPanel.setSize(layersW, layersH);
                forcePanelRedraw = true;
            }

            // Only redraw panel buffer when the panel reports dirty or we force it
            if (forcePanelRedraw || layersPanel.isDirty()) {
                layersPanel.draw(layersBuffer);
                forcePanelRedraw = false;
            }

            blit(layersBuffer, backbuffer, layersX, layersY);

            if (debugOverlay) {
                drawDebugBounds(backbuffer, layersX, layersY, layersW, layersH);
            }
        }
    }

    /** Show/hide the Layers panel overlay. */
    public void setShowLayers(boolean show) {
        if (this.showLayers != show) {
            this.showLayers = show;
            if (!show) {
                // ensure any hover state is cleared when hiding
                layersPanel.onMouseLeave();
            }
            forcePanelRedraw = true;
        }
    }
    public void toggleLayers() { setShowLayers(!showLayers); }

    /** Enable/disable drawing of a debug outline around the panel. */
    public void setDebugOverlay(boolean enabled) { this.debugOverlay = enabled; }

    /** Call when layers add/remove/rename occurs. */
    public void refreshData() {
        layersPanel.refreshData();
        forcePanelRedraw = true;
    }

    // ====== input forwarding =====================================================

    public void onMouseMove(int x, int y) {
        if (showLayers && insideLayers(x, y)) {
            layersPanel.onMouseMove(x - layersX, y - layersY);
        } else {
            layersPanel.onMouseLeave();
        }
    }

    /** button: 0=left, 1=right, 2=middle */
    public void onMouseDown(int x, int y, int button) {
        if (showLayers && insideLayers(x, y)) {
            layersPanel.onMouseDown(x - layersX, y - layersY, button);
        }
    }

    /** Keep this for host symmetry; panel has no onMouseUp. */
    public void onMouseUp(int x, int y, int button) {
        // Update hover/leave state on release so panel can end gestures via move/leave logic.
        if (showLayers && insideLayers(x, y)) {
            layersPanel.onMouseMove(x - layersX, y - layersY);
        } else {
            layersPanel.onMouseLeave();
        }
    }

    /** positive deltaY scrolls down content */
    public void onMouseScroll(int x, int y, int deltaY) {
        if (showLayers && insideLayers(x, y)) {
            layersPanel.onMouseScroll(deltaY);
        }
    }

    // ====== (optional) layout controls ===========================================

    /** Move/resize the Layers panel at runtime. */
    public void setLayersPanelBounds(int x, int y, int w, int h) {
        this.layersX = x;
        this.layersY = y;
        this.layersW = clamp(w, MIN_PANEL_W, MAX_PANEL_W);
        this.layersH = Math.max(1, h);
        ensureLayersBuffer();
        layersPanel.setSize(layersW, layersH);
        forcePanelRedraw = true;
    }

    /** Set only the width; height follows the viewport size on resize(). */
    public void setLayersPanelWidth(int w) {
        this.layersW = clamp(w, MIN_PANEL_W, MAX_PANEL_W);
        ensureLayersBuffer();
        layersPanel.setSize(layersW, layersH);
        forcePanelRedraw = true;
    }

    // ====== internals ============================================================

    private void ensureLayersBuffer() {
        if (layersBuffer == null || width(layersBuffer) != layersW || height(layersBuffer) != layersH) {
            layersBuffer = new SBRawImage(layersW, layersH); // panel draws its own opaque bg
        }
    }

    private boolean insideLayers(int x, int y) {
        return x >= layersX && x < layersX + layersW && y >= layersY && y < layersY + layersH;
    }

    private static int clamp(int v, int lo, int hi) {
        return (v < lo) ? lo : (v > hi) ? hi : v;
    }

    private void drawDebugBounds(SBRawImage dst, int x, int y, int w, int h) {
        SBGraphics2D dg = new SBGraphics2D(dst);
        dg.setColor(DEBUG_OUTLINE.argb());
        dg.drawRect(x, y, w, h);
        int t = 6; // little "L" ticks in the corners
        dg.drawLine(x, y, x + t, y);                     dg.drawLine(x, y, x, y + t);
        dg.drawLine(x + w - 1, y, x + w - 1 - t, y);     dg.drawLine(x + w - 1, y, x + w - 1, y + t);
        dg.drawLine(x, y + h - 1, x + t, y + h - 1);     dg.drawLine(x, y + h - 1, x, y + h - 1 - t);
        dg.drawLine(x + w - 1, y + h - 1, x + w - 1 - t, y + h - 1);
        dg.drawLine(x + w - 1, y + h - 1, x + w - 1, y + h - 1 - t);
    }
}
