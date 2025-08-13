package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.LayersPanel.VPLayerPanel;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.color.SBColor;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.Objects;

import static com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*; // width(), height(), blit(...)

/**
 * Headless SBEngine editor shell (no Swing/AWT).
 * - Owns and lays out editor overlays (e.g., Layers panel)
 * - Draws overlays into a provided SBRawImage (your main backbuffer)
 * - Forwards mouse input to child panels
 *
 * Host (RIG) usage:
 *   VPEditorFrame editor = new VPEditorFrame(vp, rigTextAndDialogs);
 *   editor.resize(windowW, windowH);
 *   // Per frame:
 *   renderViewportScene(... into backbuffer ...);
 *   editor.drawOverlays(backbuffer); // composites UI overlays onto the same buffer
 *   present(backbuffer);
 *   // Input:
 *   editor.onMouseMove(x,y); editor.onMouseDown(x,y,button); editor.onMouseScroll(dy);
 */
public final class VPEditorFrame {

    // ====== layout/config ======
    private static final int PANEL_MARGIN = 12;

    // SBColor palette (single source of truth)
    private static final SBColor UI_BG = SBColor.argb(0x00000000); // overlays are drawn directly; keep transparent

    private final VPManager vp;

    // Panels (headless)
    private final VPLayerPanel layersPanel;

    // simple layout rect for layers panel (top-left)
    private int layersX = PANEL_MARGIN;
    private int layersY = PANEL_MARGIN + 64; // leave room for future top bar if you add one
    private int layersW = 260;
    private int layersH = 520;

    // cached panel backbuffer
    private SBRawImage layersBuffer;

    // editor area
    private int width, height;

    // RIG text/dialog bridge
    public interface RigBridge {
        void drawText(SBRawImage dst, int x, int y, String text, int argb);
        String prompt(String title, String initial);
        boolean confirm(String message);
        void requestRepaint();
    }
    @SuppressWarnings("unused")
    private final RigBridge rig;

    public VPEditorFrame(VPManager vp, RigBridge rig) {
        this.vp = Objects.requireNonNull(vp, "vp");
        this.rig = Objects.requireNonNull(rig, "rig");

        // headless Layers panel with SBColor + accessors
        this.layersPanel = new VPLayerPanel(vp, layersW, layersH, new VPLayerPanel.PanelListener() {
            @Override public void drawText(SBRawImage dst, int x, int y, String text, int argb) { rig.drawText(dst, x, y, text, argb); }
            @Override public String  prompt(String title, String initial) { return rig.prompt(title, initial); }
            @Override public boolean confirm(String message) { return rig.confirm(message); }
            @Override public void requestRepaint() { rig.requestRepaint(); }
        });

        // boot convenience: center camera now (no Swing invokeLater)
        this.vp.centerCameraOnOrigin();
    }

    // ====== public API ===========================================================

    /** Resize the editor canvas; call when your window/backbuffer changes. */
    public void resize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        this.width = w;
        this.height = h;
        ensureLayersBuffer();
        layersPanel.setSize(layersW, layersH);
    }

    /**
     * Draw editor overlays into the given backbuffer (scene must already be drawn).
     * Overlays are composited in-place.
     */
    public void drawOverlays(SBRawImage backbuffer) {
        if (width(backbuffer) != width || height(backbuffer) != height) {
            resize(width(backbuffer), height(backbuffer));
        }

        // optional: clear overlay regions (we draw panels opaquely, so skip)
        SBGraphics2D g = new SBGraphics2D(backbuffer);
        g.setColor(UI_BG.argb()); // currently no-op fill

        // draw Layers panel into its buffer, then blit to main backbuffer
        if (layersBuffer == null || width(layersBuffer) != layersW || height(layersBuffer) != layersH) {
            ensureLayersBuffer();
        }
        if (layersPanel.isDirty()) {
            layersPanel.draw(layersBuffer);
        }
        blit(layersBuffer, backbuffer, layersX, layersY);
    }

    /** You can call this when layers add/remove/rename occurs. */
    public void refreshData() {
        layersPanel.refreshData();
    }

    // ====== input forwarding =====================================================

    public void onMouseMove(int x, int y) {
        if (insideLayers(x, y)) {
            layersPanel.onMouseMove(x - layersX, y - layersY);
        } else {
            layersPanel.onMouseLeave();
        }
    }

    /** button: 0=left, 1=right, 2=middle */
    public void onMouseDown(int x, int y, int button) {
        if (insideLayers(x, y)) {
            layersPanel.onMouseDown(x - layersX, y - layersY, button);
        }
    }

    /** positive deltaY scrolls down content */
    public void onMouseScroll(int x, int y, int deltaY) {
        if (insideLayers(x, y)) {
            layersPanel.onMouseScroll(deltaY);
        }
    }

    // ====== internals ============================================================

    private void ensureLayersBuffer() {
        if (layersBuffer == null || width(layersBuffer) != layersW || height(layersBuffer) != layersH) {
            layersBuffer = new SBRawImage(layersW, layersH);
        }
    }

    private boolean insideLayers(int x, int y) {
        return x >= layersX && x < layersX + layersW && y >= layersY && y < layersY + layersH;
    }

    // ---- (optional) programmatic layout APIs if you want to move/resize panels --
    public void setLayersPanelBounds(int x, int y, int w, int h) {
        this.layersX = x; this.layersY = y; this.layersW = w; this.layersH = h;
        ensureLayersBuffer();
        layersPanel.setSize(w, h);
    }
}
