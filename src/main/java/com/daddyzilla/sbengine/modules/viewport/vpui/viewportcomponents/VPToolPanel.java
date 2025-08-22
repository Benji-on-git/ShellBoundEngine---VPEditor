package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbtextrenderer.SBTextRenderer;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;

import java.util.ArrayList;
import java.util.List;

/** In-engine HUD tool palette (no AWT/Swing). */
public final class VPToolPanel implements CoreRenderable2D {

    // layout
    private static final int PAD   = 6;
    private static final int GAP   = 6;
    private static final int BTN_W_DEFAULT = 96;
    private static final int BTN_H_DEFAULT = 22;

    // colors
    private static final int COL_BG       = ColorObject.argb(0xDD1E1E1E).argb();
    private static final int COL_BORDER   = ColorObject.argb(0xFF3A3A3A).argb();
    private static final int COL_BTN      = ColorObject.argb(0xFF2C2C2C).argb();
    private static final int COL_BTN_HOT  = ColorObject.argb(0xFF3A3A3A).argb();
    private static final int COL_TEXT     = ColorObject.argb(0xFFEFEFEF).argb();
    private static final int COL_ACTIVE   = ColorObject.argb(0xFF3266CC).argb();

    private final EditorToolManager tools;

    // placement (stored as ints; reported as float to match Renderable)
    private int px = 12, py = 12;
    private int pw, ph;

    // button size (configurable via size())
    private int btnW = BTN_W_DEFAULT;
    private int btnH = BTN_H_DEFAULT;

    private final List<Button> buttons = new ArrayList<>();
    private int hoverIndex = -1;

    // text settings (bitmap font)
    private int textScale = 2; // 5x7 @ scale 2 = 10x14 pixels, fits nicely in 22px height

    public VPToolPanel(EditorToolManager toolManager) {
        this.tools = toolManager;
        addButton("Placement", () -> tools.activate("Placement"));
        addButton("Selection", () -> tools.activate("Selection"));
        addButton("Deletion",  () -> tools.activate("Deletion"));
        relayout();
    }

    /* ---------- public fluent API ---------- */

    public VPToolPanel at(int x, int y) { this.px = x; this.py = y; return this; }

    /** Sets per-button width/height. */
    public VPToolPanel size(int buttonWidth, int buttonHeight) {
        if (buttonWidth  > 0) this.btnW = buttonWidth;
        if (buttonHeight > 0) this.btnH = buttonHeight;
        relayout();
        return this;
    }

    /** Returns true if consumed. Call from your RIG mouse bridge. */
    public boolean onMouse(int type, int gx, int gy, int button, int wheel, int mods, long timeNanos) {
        switch (type) {
            case 0 /*MOVE*/ -> {
                hoverIndex = hitIndex(gx, gy);
                return contains(gx, gy);
            }
            case 1 /*DOWN*/ -> {
                int idx = hitIndex(gx, gy);
                if (idx >= 0 && button == 0) { buttons.get(idx).action.run(); return true; }
                return false;
            }
            case 2 /*UP*/    -> { return contains(gx, gy); }
            case 3 /*WHEEL*/ -> { return contains(gx, gy); }
        }
        return false;
    }

    /* ---------- Renderable ---------- */

    @Override
    public void render(SBGraphics2D g, CoreCameraContract camera) {
        // panel
        g.setColor(COL_BG).fillRect(px, py, pw, ph);
        g.setColor(COL_BORDER).drawRect(px, py, pw, ph);

        // buttons
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i);
            int bx = px + PAD + i * (btnW + GAP);
            int by = py + PAD;

            int bg = (i == hoverIndex ? COL_BTN_HOT : COL_BTN);
            g.setColor(bg).fillRect(bx, by, btnW, btnH);
            g.setColor(COL_BORDER).drawRect(bx, by, btnW, btnH);

            if (isActive(b.label)) {
                g.setColor(COL_ACTIVE).fillRect(bx + 2, by + btnH - 3, btnW - 4, 2);
            }

            drawCenteredLabel(g, b.label, bx, by, btnW, btnH);
        }
    }

    @Override public IntRect2D getBounds() { return new IntRect2D(px, py, pw, ph); }
    @Override public boolean contains(int gx, int gy) { return gx >= px && gx < (px + pw) && gy >= py && gy < (py + ph); }
    @Override public float getX() { return (float) px; }
    @Override public float getY() { return (float) py; }
    @Override public CoreRenderable2D clone() { return this; }

    /* ---------- internals ---------- */

    private void addButton(String label, Runnable action) { buttons.add(new Button(label, action)); }

    private void relayout() {
        int totalW = PAD + PAD + (buttons.size() * btnW) + Math.max(0, buttons.size() - 1) * GAP;
        this.pw = Math.max(totalW, PAD + PAD + btnW);
        this.ph = PAD + PAD + btnH;
    }

    private int hitIndex(int gx, int gy) {
        if (!contains(gx, gy)) return -1;
        int x = gx - (px + PAD), y = gy - (py + PAD);
        for (int i = 0, bx = 0; i < buttons.size(); i++, bx += btnW + GAP) {
            if (x >= bx && x < bx + btnW && y >= 0 && y < btnH) return i;
        }
        return -1;
    }

    private boolean isActive(String label) {
        try {
            String cur = tools.getActiveToolName();
            return label.equalsIgnoreCase(cur);
        } catch (Throwable ignore) {
            return "Placement".equalsIgnoreCase(label);
        }
    }

    /** Center the text in the button, scaling/truncating as needed to fit. */
    private void drawCenteredLabel(SBGraphics2D g, String label, int x, int y, int w, int h) {
        if (label == null) label = "";
        int scale = textScale;

        // try scale 2 first, then fall back to 1 if too wide
        int[] m = SBTextRenderer.measure(label, scale);
        if (m[0] > w - 8 && scale > 1) {
            scale = 1;
            m = SBTextRenderer.measure(label, scale);
        }

        // if it's still too wide, truncate with ellipsis
        if (m[0] > w - 8) {
            label = ellipsizeToFit(label, w - 8, scale);
            m = SBTextRenderer.measure(label, scale);
        }

        int tx = x + (w - m[0]) / 2;
        int ty = y + (h - m[1]) / 2;

        SBTextRenderer.drawText(g, label, tx, ty, scale, COL_TEXT);
    }

    private static String ellipsizeToFit(String s, int maxWidth, int scale) {
        if (s == null) return "";
        final String ELL = "…";
        if (SBTextRenderer.measure(s, scale)[0] <= maxWidth) return s;

        // keep chopping characters until it fits with an ellipsis
        String base = s;
        while (base.length() > 0) {
            String cand = base + ELL;
            if (SBTextRenderer.measure(cand, scale)[0] <= maxWidth) return cand;
            base = base.substring(0, base.length() - 1);
        }
        return ELL;
    }

    private static final class Button {
        final String label; final Runnable action;
        Button(String l, Runnable a) { label = l; action = a; }
    }
}
