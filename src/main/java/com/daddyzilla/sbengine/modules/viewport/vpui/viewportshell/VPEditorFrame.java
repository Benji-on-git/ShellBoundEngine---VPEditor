package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.layers.VPLayerPanel;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.color.SBColor;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.Objects;

import static com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*;

public final class VPEditorFrame {

    private static final int PANEL_MARGIN     = 12;
    private static final int TOP_BAR_GAP      = 64;
    private static final int MIN_PANEL_W      = 200;
    private static final int MAX_PANEL_W      = 480;
    private static final int DEFAULT_PANEL_W  = 320;

    private static final SBColor UI_BG        = SBColor.argb(0x00000000);

    private static final boolean DEBUG_OVERLAY_DEFAULT = false;
    private static final SBColor DEBUG_OUTLINE = SBColor.argb(0x66FFAA00);

    private final VPManager vp;
    private final VPLayerPanel layersPanel;

    private boolean showLayers = true;
    private int layersX = PANEL_MARGIN;
    private int layersY = PANEL_MARGIN + TOP_BAR_GAP;
    private int layersW = DEFAULT_PANEL_W;
    private int layersH = 1;

    private SBRawImage layersBuffer;

    private int width, height;
    private boolean forcePanelRedraw = true;
    private boolean debugOverlay = DEBUG_OVERLAY_DEFAULT;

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

        this.layersPanel = new VPLayerPanel(vp, layersW, layersH, new VPLayerPanel.PanelListener() {
            @Override public void   drawText(SBRawImage dst, int x, int y, String text, int argb) { rig.drawText(dst, x, y, text, argb); }
            @Override public String prompt(String title, String initial)                           { return rig.prompt(title, initial); }
            @Override public boolean confirm(String message)                                       { return rig.confirm(message); }
            @Override public void   requestRepaint()                                               { rig.requestRepaint(); }
        });

        this.vp.centerCameraOnOrigin();
    }

    public void resize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        this.width  = w;
        this.height = h;

        int usableH = Math.max(1, h - (PANEL_MARGIN * 2) - TOP_BAR_GAP);
        this.layersH = usableH;

        this.layersW = clamp(this.layersW, MIN_PANEL_W, Math.min(MAX_PANEL_W, Math.max(MIN_PANEL_W, w / 2)));

        ensureLayersBuffer();
        layersPanel.setSize(layersW, layersH);
        forcePanelRedraw = true;
    }

    public void drawOverlays(SBRawImage backbuffer) {
        int bw = width(backbuffer), bh = height(backbuffer);
        if (bw != width || bh != height) {
            resize(bw, bh);
        }

        SBGraphics2D g = new SBGraphics2D(backbuffer);
        g.setColor(UI_BG.argb());

        if (showLayers) {
            if (layersBuffer == null || width(layersBuffer) != layersW || height(layersBuffer) != layersH) {
                ensureLayersBuffer();
                layersPanel.setSize(layersW, layersH);
                forcePanelRedraw = true;
            }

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

    public void setShowLayers(boolean show) {
        if (this.showLayers != show) {
            this.showLayers = show;
            forcePanelRedraw = true;
        }
    }
    public void toggleLayers() { setShowLayers(!showLayers); }

    public void setDebugOverlay(boolean enabled) { this.debugOverlay = enabled; }

    public void refreshData() {
        layersPanel.refreshData();
        forcePanelRedraw = true;
    }

    // ---------- input ----------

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

    /** Keep this for host symmetry; no direct call into panel (it has no onMouseUp). */
    public void onMouseUp(int x, int y, int button) {
        // Update hover/leave state on release; panels can end gestures in onMouseMove/Leave logic.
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

    // ---------- layout helpers ----------

    public void setLayersPanelBounds(int x, int y, int w, int h) {
        this.layersX = x;
        this.layersY = y;
        this.layersW = clamp(w, MIN_PANEL_W, MAX_PANEL_W);
        this.layersH = Math.max(1, h);
        ensureLayersBuffer();
        layersPanel.setSize(layersW, layersH);
        forcePanelRedraw = true;
    }

    public void setLayersPanelWidth(int w) {
        this.layersW = clamp(w, MIN_PANEL_W, MAX_PANEL_W);
        ensureLayersBuffer();
        layersPanel.setSize(layersW, layersH);
        forcePanelRedraw = true;
    }

    // ---------- internals ----------

    private void ensureLayersBuffer() {
        if (layersBuffer == null || width(layersBuffer) != layersW || height(layersBuffer) != layersH) {
            layersBuffer = new SBRawImage(layersW, layersH);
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
        int t = 6;
        dg.drawLine(x, y, x + t, y);                     dg.drawLine(x, y, x, y + t);
        dg.drawLine(x + w - 1, y, x + w - 1 - t, y);     dg.drawLine(x + w - 1, y, x + w - 1, y + t);
        dg.drawLine(x, y + h - 1, x + t, y + h - 1);     dg.drawLine(x, y + h - 1, x, y + h - 1 - t);
        dg.drawLine(x + w - 1, y + h - 1, x + w - 1 - t, y + h - 1);
        dg.drawLine(x + w - 1, y + h - 1, x + w - 1, y + h - 1 - t);
    }
}
