package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

import java.util.Objects;

/**
 * Headless SBEngine editor shell (no Swing/AWT).
 * - Owns and lays out editor overlays (HUD bar + Layer panel)
 * - Draws overlays into a provided SBRawImage (your main backbuffer)
 * - Forwards mouse input to child overlays
 *
 * Host usage:
 *   VPEditorFrame editor = new VPEditorFrame(vpManager, rigBridge, assets);
 *   editor.resize(windowW, windowH);
 *   editor.drawOverlays(backbuffer);
 *   editor.onMouseMove(x,y);
 *   editor.onMouseDown(x,y,button);
 *   editor.onMouseUp(x,y,button);
 *   editor.onMouseScroll(x,y,deltaY);
 */
public final class VPEditorFrame {

    // Bridge provided by the viewport for text & repaint hooks
    public interface RigBridge {
        void    drawText(SBRawImage dst, int x, int y, String str, int argb);
        String  prompt(String title, String initial);
        boolean confirm(String message);
        void    requestRepaint();
    }

    // Lightweight asset resolver for icons/images (key -> image)
    public interface Assets {
        SBRawImage get(String key);
    }

    private final VPManager manager;
    private final RigBridge bridge;
    private final Assets    assets;

    private int width  = 1;
    private int height = 1;

    /** Preferred: pass a typed Assets provider. */
    public VPEditorFrame(VPManager manager, RigBridge bridge, Assets assets) {
        this.manager = Objects.requireNonNull(manager, "manager");
        this.bridge  = Objects.requireNonNull(bridge, "bridge");
        this.assets  = Objects.requireNonNull(assets, "assets");
    }

    /** Resize editor overlay layout to match viewport window. */
    public void resize(int w, int h) {
        width  = Math.max(1, w);
        height = Math.max(1, h);
        // recompute panel rects here if needed
    }

    /** Draw all overlays into the provided backbuffer. */
    public void drawOverlays(SBRawImage dst) {
        if (dst == null) return;

        // Example: label current canvas mode
        bridge.drawText(dst, 12, 14, "Canvas: " + manager.getCanvasMode(), 0xFFEFEFEF);

        // Example for when you add a blitter:
        // String key = (manager.getCanvasMode() == CanvasMode.TILED)
        //        ? "icons/ui_actions/CanvasMode/TILED"
        //        : "icons/ui_actions/CanvasMode/FREE";
        // SBRawImage icon = assets.get(key);
        // if (icon != null) {
        //     SBRawImageUtils.blit(icon, dst, 12, 28); // your own blit util
        // }
    }

    // Mouse routing (forward to panels when added)
    public void onMouseMove(int x, int y) { }
    public void onMouseDown(int x, int y, int button) { }
    public void onMouseUp(int x, int y, int button) { }
    public void onMouseScroll(int x, int y, int deltaY) { }

    // Accessors
    public int width()  { return width; }
    public int height() { return height; }
    public VPManager manager()   { return manager; }
    public RigBridge bridge()    { return bridge; }
    public Assets assets()       { return assets; }
}
