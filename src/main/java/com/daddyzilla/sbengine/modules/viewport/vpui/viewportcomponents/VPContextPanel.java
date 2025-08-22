package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import static com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/**
 * Headless context panel (no Swing/AWT).
 * Renders itself into an SBRawImage and accepts mouse input.
 * Host (RIG) provides text rendering and repaint via Listener.
 */
public final class VPContextPanel {

    // --- layout ---
    private static final int HEADER_H = 28;
    private static final int PAD = 8;
    private static final int BTN_W = 24;
    private static final int BTN_H = 20;
    private static final int BTN_X = 6;   // inside header
    private static final int BTN_Y = 4;

    // --- colors (SBColor = single source of truth) ---
    private static final ColorObject COL_BG        = ColorObject.argb(0xFFF0F0F0);
    private static final ColorObject COL_HEADER_BG = ColorObject.argb(0xFFE6E6E6);
    private static final ColorObject COL_BORDER    = ColorObject.argb(0xFFB0B0B0);
    private static final ColorObject COL_TEXT      = ColorObject.argb(0xFF202020);
    private static final ColorObject COL_BTN_BG    = ColorObject.argb(0xFFD9D9D9);
    private static final ColorObject COL_BTN_BG_H  = ColorObject.argb(0xFFE2E2E2);
    private static final ColorObject COL_BTN_FG    = ColorObject.argb(0xFF404040);

    // --- deps/state ---
    @SuppressWarnings("unused")
    private final VPManager vpManager;
    private final Listener listener;

    private int width = 200;
    private int height = 600;

    private boolean visible = true;
    private boolean dirty = true;

    // hover state
    private boolean btnHover = false;

    /** RIG host bridge for text + repaint. */
    public interface Listener {
        void drawText(SBRawImage dst, int x, int y, String text, int argb);
        void requestRepaint();
    }

    public VPContextPanel(VPManager vpManager, Listener listener) {
        this.vpManager = vpManager;
        this.listener = listener;
    }

    // --- public API --------------------------------------------------------------

    public void setSize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        if (w != this.width || h != this.height) {
            this.width = w;
            this.height = h;
            markDirty();
        }
    }

    public void setVisible(boolean v) {
        if (this.visible != v) {
            this.visible = v;
            markDirty();
        }
    }

    public boolean isVisible() { return visible; }

    /** Host calls when it wants the panel to render into dst. */
    public void draw(SBRawImage dst) {
        if (!visible) return;

        // keep in sync with target size if host didn't set explicitly
        int W = width(dst), H = height(dst);
        if (W != width || H != height) {
            width = W; height = H;
        }

        SBGraphics2D g = new SBGraphics2D(dst);

        // body
        g.setColor(COL_BG.argb()).fillRect(0, 0, width, height);
        g.setColor(COL_BORDER.argb()).drawRect(0, 0, width, height);

        // header
        g.setColor(COL_HEADER_BG.argb()).fillRect(0, 0, width, HEADER_H);
        g.setColor(COL_BORDER.argb()).drawRect(0, 0, width, HEADER_H);

        // minimize button (top-left)
        int bx = BTN_X, by = BTN_Y;
        int bw = BTN_W, bh = BTN_H;
        g.setColor((btnHover ? COL_BTN_BG_H : COL_BTN_BG).argb()).fillRect(bx, by, bw, bh);
        g.setColor(COL_BORDER.argb()).drawRect(bx, by, bw, bh);

        // draw a simple right-pointing chevron
        g.setColor(COL_BTN_FG.argb());
        int cx = bx + bw/2 - 3;
        int cy = by + bh/2;
        g.drawLine(cx - 2, cy - 3, cx + 2, cy    );
        g.drawLine(cx - 2, cy + 3, cx + 2, cy    );

        // title
        if (listener != null) {
            listener.drawText(dst, bx + bw + PAD, HEADER_H/2 + 5, "Context Panel (layers, props, anim)", COL_TEXT.argb());
        }

        // placeholder body text
        if (listener != null) {
            listener.drawText(dst, PAD, HEADER_H + 24, "— content goes here —", COL_TEXT.argb());
        }

        dirty = false;
    }

    public boolean isDirty() { return dirty; }

    // --- input -------------------------------------------------------------------

    public void onMouseMove(int x, int y) {
        if (!visible) return;
        boolean h = hitButton(x, y);
        if (h != btnHover) {
            btnHover = h;
            markDirty();
        }
    }

    /** button: 0=left, 1=right, 2=middle */
    public void onMouseDown(int x, int y, int button) {
        if (!visible) return;
        if (button == 0 && hitButton(x, y)) {
            // "minimize": hide self; host layout should stop drawing this panel
            setVisible(false);
        }
    }

    public void onMouseLeave() {
        if (!visible) return;
        if (btnHover) {
            btnHover = false;
            markDirty();
        }
    }

    // --- internals ---------------------------------------------------------------

    private boolean hitButton(int x, int y) {
        return x >= BTN_X && x < BTN_X + BTN_W && y >= BTN_Y && y < BTN_Y + BTN_H;
    }

    private void markDirty() {
        dirty = true;
        if (listener != null) listener.requestRepaint();
    }
}
