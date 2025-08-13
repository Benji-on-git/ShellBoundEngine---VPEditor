package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.color.SBColor;

import java.util.ArrayList;
import java.util.List;

/** In-engine HUD tool palette (no AWT/Swing). */
public final class VPToolPanel implements Renderable {

    // layout
    private static final int PAD = 6;
    private static final int GAP = 6;
    private static final int BTN_H = 22;
    private static final int BTN_W = 96;

    // colors
    private static final int COL_BG       = SBColor.argb(0xDD1E1E1E).argb();
    private static final int COL_BORDER   = SBColor.argb(0xFF3A3A3A).argb();
    private static final int COL_BTN      = SBColor.argb(0xFF2C2C2C).argb();
    private static final int COL_BTN_HOT  = SBColor.argb(0xFF3A3A3A).argb();
    private static final int COL_TEXT     = SBColor.argb(0xFFEFEFEF).argb();
    private static final int COL_ACTIVE   = SBColor.argb(0xFF3266CC).argb();

    private final EditorToolManager tools;

    // placement (stored as ints; reported as float to match Renderable)
    private int px = 12, py = 12;
    private int pw = PAD + PAD + BTN_W;
    private int ph = PAD + PAD + BTN_H;

    private final List<Button> buttons = new ArrayList<>();
    private int hoverIndex = -1;

    public VPToolPanel(EditorToolManager toolManager) {
        this.tools = toolManager;
        addButton("Placement", () -> tools.activate("Placement"));
        addButton("Selection", () -> tools.activate("Selection"));
        addButton("Deletion",  () -> tools.activate("Deletion"));
        layoutH();
    }

    /* ---------- public fluent API ---------- */

    public VPToolPanel at(int x, int y) { this.px = x; this.py = y; return this; }
    public VPToolPanel size(int buttonWidth, int buttonHeight) {
        layoutH(buttonWidth, buttonHeight);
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
    public void render(SBGraphics2D g, Camera camera) {
        // panel
        g.setColor(COL_BG).fillRect(px, py, pw, ph);
        g.setColor(COL_BORDER).drawRect(px, py, pw, ph);

        // buttons
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i);
            int bx = px + PAD + i * (BTN_W + GAP);
            int by = py + PAD;

            int bg = (i == hoverIndex ? COL_BTN_HOT : COL_BTN);
            g.setColor(bg).fillRect(bx, by, BTN_W, BTN_H);
            g.setColor(COL_BORDER).drawRect(bx, by, BTN_W, BTN_H);

            if (isActive(b.label)) {
                g.setColor(COL_ACTIVE).fillRect(bx + 2, by + BTN_H - 3, BTN_W - 4, 2);
            }
            drawCenteredTickForText(g, b.label, bx, by, BTN_W, BTN_H);
        }
    }

    @Override public IntRect2D getBounds() { return new IntRect2D(px, py, pw, ph); }
    @Override public boolean contains(int gx, int gy) { return gx >= px && gx < (px + pw) && gy >= py && gy < (py + ph); }
    @Override public float getX() { return (float) px; }
    @Override public float getY() { return (float) py; }
    @Override public Renderable clone() { return this; }

    /* ---------- internals ---------- */

    private void addButton(String label, Runnable action) { buttons.add(new Button(label, action)); }
    private void layoutH() { layoutH(BTN_W, BTN_H); }
    private void layoutH(int btnW, int btnH) {
        int totalW = PAD + PAD + (buttons.size() * btnW) + Math.max(0, buttons.size() - 1) * GAP;
        this.pw = Math.max(totalW, PAD + PAD + btnW);
        this.ph = PAD + PAD + btnH;
    }
    private int hitIndex(int gx, int gy) {
        if (!contains(gx, gy)) return -1;
        int x = gx - (px + PAD), y = gy - (py + PAD);
        for (int i = 0, bx = 0; i < buttons.size(); i++, bx += BTN_W + GAP) {
            if (x >= bx && x < bx + BTN_W && y >= 0 && y < BTN_H) return i;
        }
        return -1;
    }
    private boolean isActive(String label) {
        try { String cur = tools.getActiveToolName(); return label.equalsIgnoreCase(cur); }
        catch (Throwable ignore) { return "Placement".equalsIgnoreCase(label); }
    }
    private void drawCenteredTickForText(SBGraphics2D g, String text, int x, int y, int w, int h) {
        int tx = x + (w / 2) - Math.min(w - 16, Math.max(18, text.length() * 4)) / 2;
        int ty = y + h / 2;
        g.setColor(COL_TEXT).drawLine(tx, ty, tx + Math.min(w - 16, Math.max(18, text.length() * 4)), ty);
    }
    private static final class Button { final String label; final Runnable action; Button(String l, Runnable a){label=l;action=a;} }
}
