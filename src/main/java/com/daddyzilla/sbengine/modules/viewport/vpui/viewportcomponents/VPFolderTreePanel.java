package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Headless folder tree HUD panel (no Swing/AWT).
 * Draws into the viewport using SBGraphics2D. Text is bridged via Listener.
 *
 * Usage:
 *   VPFolderTreePanel tree = new VPFolderTreePanel(new File(System.getProperty("user.dir")));
 *   tree.setBounds(16, 60, 300, 420);
 *   // Forward RIG mouse to onMouse(...):
 *   // if (tree.onMouse(type, gx, gy, button, wheelDelta, mods, time)) consume;
 *   // Render each frame: renderer.render(state, tree);
 */
public final class VPFolderTreePanel implements Renderable {

    // ---------------- Layout ----------------
    private static final int HEADER_H  = 28;
    private static final int ROW_H     = 20;
    private static final int PAD_X     = 8;
    private static final int PAD_Y     = 6;
    private static final int INDENT_PX = 16;
    private static final int ICON_W    = 14;
    private static final int ICON_H    = 12;
    private static final int ARROW_W   = 10;
    private static final int ARROW_H   = 8;
    private static final int BTN_W     = 24;
    private static final int BTN_H     = 20;

    // ---------------- Colors (ARGB) ----------------
    private static final int COL_BG         = 0xFFF7F7F7;
    private static final int COL_BORDER     = 0xFFB0B0B0;
    private static final int COL_HEADER_BG  = 0xFFECECEC;
    private static final int COL_HEADER_TXT = 0xFF202020;
    private static final int COL_BTN_BG     = 0xFFD9D9D9;
    private static final int COL_BTN_BG_H   = 0xFFE2E2E2;
    private static final int COL_ICON       = 0xFF6A6A6A;
    private static final int COL_TEXT       = 0xFF202020;
    private static final int COL_TEXT_DIM   = 0xFF6A6A6A;
    private static final int COL_SEL_BG     = 0xFFCCE5FF;
    private static final int COL_HOVER_BG   = 0xFFEDEDED;

    // ---------------- Host bridge for text ----------------
    public interface Listener {
        void drawText(SBGraphics2D g, int x, int y, String text, int argb);
        default void requestRepaint() {}
        default void onSelect(File f) {}
        default void onOpen(File f) {}
    }

    // ---------------- Tree model ----------------
    private static final class Node {
        final File file;
        final boolean dir;
        boolean expanded;
        boolean loaded;
        final List<Node> children = new ArrayList<>();
        Node(File f) { this.file = f; this.dir = f.isDirectory(); }
    }
    private static final class Row {
        final Node node; final int depth;
        Row(Node n, int d) { node = n; depth = d; }
    }

    // ---------------- State ----------------
    private Listener listener;
    private Node root;

    private int px = 0, py = 0, pw = 220, ph = 600; // panel bounds
    private boolean visible = true;
    private boolean dirty   = true;

    private int scrollY = 0;
    private int hoverRow = -1;
    private boolean hoverMinBtn = false;
    private Node selected = null;
    private long lastClickTimeMs = 0;
    private int lastClickRow = -1;

    private static final int PAD_GRIDS = 5; // (kept from earlier design; not strictly needed now)

    // ---------------- Public API ----------------
    public VPFolderTreePanel(File rootFolder) {
        setRoot(rootFolder != null ? rootFolder : new File(System.getProperty("user.dir")));
    }

    public VPFolderTreePanel setListener(Listener l) { this.listener = l; return this; }

    public VPFolderTreePanel setBounds(int x, int y, int w, int h) {
        this.px = x; this.py = y; if (w > 0) this.pw = w; if (h > 0) this.ph = h;
        clampScroll(); markDirty(); return this;
    }
    public VPFolderTreePanel at(int x, int y) { return setBounds(x, y, pw, ph); }
    public VPFolderTreePanel size(int w, int h){ return setBounds(px, py, w, h); }

    public VPFolderTreePanel setVisible(boolean v) { this.visible = v; markDirty(); return this; }
    public boolean isVisible() { return visible; }

    public VPFolderTreePanel setRoot(File rootFile) {
        this.root = new Node(rootFile);
        this.root.expanded = true;
        this.root.loaded = false;
        this.scrollY = 0;
        this.selected = null;
        markDirty();
        return this;
    }

    public boolean isDirty() { return dirty; }

    // ---------------- Renderable ----------------
    @Override
    public void render(SBGraphics2D g, Camera cam) {
        if (!visible) return;

        // Panel background & border
        g.setColor(COL_BG).fillRect(px, py, pw, ph);
        g.setColor(COL_BORDER).drawRect(px, py, pw, ph);

        // Header
        g.setColor(COL_HEADER_BG).fillRect(px, py, pw, HEADER_H);
        g.setColor(COL_BORDER).drawRect(px, py, pw, HEADER_H);

        // Minimize button (top-right)
        int bx = px + pw - PAD_X - BTN_W;
        int by = py + (HEADER_H - BTN_H) / 2;
        g.setColor(hoverMinBtn ? COL_BTN_BG_H : COL_BTN_BG).fillRect(bx, by, BTN_W, BTN_H);
        g.setColor(COL_BORDER).drawRect(bx, by, BTN_W, BTN_H);
        // « chevron
        g.setColor(COL_ICON);
        int cx = bx + BTN_W/2, cy = by + BTN_H/2;
        g.drawLine(cx + 3, cy - 5, cx - 1, cy);
        g.drawLine(cx + 3, cy + 5, cx - 1, cy);

        // Title
        if (listener != null) {
            listener.drawText(g, px + PAD_X, py + HEADER_H/2 + 6, "Folders", COL_HEADER_TXT);
        }

        // Tree rows
        int contentY = py + HEADER_H + PAD_Y;
        int viewBottom = py + ph - PAD_Y;

        List<Row> rows = flattenVisible(root);
        int y = contentY - scrollY;

        for (int i = 0; i < rows.size(); i++) {
            if (y > viewBottom) break;
            if (y + ROW_H >= py + HEADER_H) {
                Row r = rows.get(i);

                // selection / hover background
                if (r.node == selected) {
                    g.setColor(COL_SEL_BG).fillRect(px, y, pw, ROW_H);
                } else if (i == hoverRow) {
                    g.setColor(COL_HOVER_BG).fillRect(px, y, pw, ROW_H);
                }

                // arrow + icon + name
                int baseX = px + PAD_X + r.depth * INDENT_PX;
                if (r.node.dir) drawArrow(g, baseX, y + (ROW_H - ARROW_H)/2, r.node.expanded);
                int iconX = baseX + ARROW_W + 4;
                drawFileIcon(g, iconX, y + (ROW_H - ICON_H)/2, r.node.dir);

                int textX = iconX + ICON_W + 6;
                if (listener != null) {
                    String name = (r.node == root)
                            ? r.node.file.getAbsolutePath()
                            : r.node.file.getName();
                    String shown = (name == null || name.isEmpty()) ? r.node.file.getPath() : name;
                    listener.drawText(g, textX, y + ROW_H/2 + 5,
                            shown, (r.node == selected ? COL_TEXT : COL_TEXT_DIM));
                }
            }
            y += ROW_H;
        }

        // Outline content area
        g.setColor(COL_BORDER).drawRect(px, contentY - 1, pw, (viewBottom - contentY) + 2);

        dirty = false;
    }

    @Override
    public IntRect2D getBounds() { return new IntRect2D(px, py, pw, ph); }

    @Override
    public VPFolderTreePanel clone() {
        VPFolderTreePanel c = new VPFolderTreePanel(root != null ? root.file : null);
        c.listener = this.listener;
        c.px = this.px; c.py = this.py; c.pw = this.pw; c.ph = this.ph;
        c.visible = this.visible;
        c.scrollY = this.scrollY;
        c.hoverRow = this.hoverRow;
        c.hoverMinBtn = this.hoverMinBtn;
        c.selected = this.selected;
        c.lastClickTimeMs = this.lastClickTimeMs;
        c.lastClickRow = this.lastClickRow;
        c.dirty = true;
        return c;
    }

    // Match your Renderable coordinate API
    @Override public float getX() { return (float) px; }
    @Override public float getY() { return (float) py; }
    @Override public int   getWidth()  { return pw; }
    @Override public int   getHeight() { return ph; }

    // ---------------- RIG input bridge (global coords) ----------------
    /** Return true if consumed. type: 0=MOVE 1=DOWN 2=UP 3=WHEEL 4=ENTER 5=EXIT 6=DRAG */
    public boolean onMouse(int type, int gx, int gy, int button, int wheelDelta, int modifiers, long timeNanos) {
        if (!visible) return false;

        boolean inside = contains(gx, gy);
        int lx = gx - px;
        int ly = gy - py;

        switch (type) {
            case 0 /*MOVE*/:
            case 6 /*DRAG*/:
                if (!inside) { onMouseLeave(); return false; }
                onMouseMove(lx, ly);
                return true;

            case 1 /*DOWN*/:
                if (!inside) return false;
                onMouseDown(lx, ly, button);
                return true;

            case 2 /*UP*/:
                // no-op for now
                return inside;

            case 3 /*WHEEL*/:
                if (!inside) return false;
                onMouseScroll(-wheelDelta * 24); // 24 px per wheel step
                return true;

            case 4 /*ENTER*/:
                return false;
            case 5 /*EXIT*/:
                onMouseLeave(); return false;
        }
        return false;
    }

    // ---------------- Internal mouse (local coords) ----------------
    private void onMouseMove(int x, int y) {
        // header hover
        hoverMinBtn = inMinButton(x, y);

        // tree hover row
        int idx = rowIndexAtY(y);
        if (idx != hoverRow) {
            hoverRow = idx;
            markDirty();
        }
    }

    private void onMouseLeave() {
        boolean was = hoverMinBtn || hoverRow != -1;
        hoverMinBtn = false;
        hoverRow = -1;
        if (was) markDirty();
    }

    private void onMouseScroll(int dy) {
        int total = totalContentHeight();
        int contentY = HEADER_H + PAD_Y;
        int maxScroll = Math.max(0, total - (ph - contentY - PAD_Y));
        int ny = scrollY + dy;
        if (ny < 0) ny = 0;
        if (ny > maxScroll) ny = maxScroll;
        if (ny != scrollY) {
            scrollY = ny;
            markDirty();
        }
    }

    /** button: 0=left, 1=right, 2=middle (local coords) */
    private void onMouseDown(int x, int y, int button) {
        // minimize
        if (button == 0 && inMinButton(x, y)) {
            setVisible(false);
            return;
        }

        int idx = rowIndexAtY(y);
        if (idx < 0) return;
        List<Row> rows = flattenVisible(root);
        if (idx >= rows.size()) return;
        Row r = rows.get(idx);

        int rowTop = HEADER_H + PAD_Y - scrollY + idx * ROW_H;
        int baseX = PAD_X + r.depth * INDENT_PX;

        boolean onArrow = r.node.dir
                && x >= baseX && x < baseX + ARROW_W
                && y >= rowTop + (ROW_H - ARROW_H)/2
                && y <  rowTop + (ROW_H + ARROW_H)/2;

        long now = System.currentTimeMillis();
        boolean doubleClick = (button == 0 && lastClickRow == idx && (now - lastClickTimeMs) < 400);
        lastClickTimeMs = now;
        lastClickRow = idx;

        if (button == 0) {
            if (onArrow && r.node.dir) {
                toggleNode(r.node);
            } else {
                select(r.node);
                if (doubleClick) open(r.node);
            }
        }
    }

    // ---------------- Helpers ----------------
    @Override
    public boolean contains(int gx, int gy) {
        return gx >= px && gx < (px + pw) && gy >= py && gy < (py + ph);
    }

    private boolean inMinButton(int x, int y) {
        int bx = pw - PAD_X - BTN_W;
        int by = (HEADER_H - BTN_H) / 2;
        return x >= bx && x < bx + BTN_W && y >= by && y < by + BTN_H;
    }

    private int rowIndexAtY(int yLocal) {
        int contentY = HEADER_H + PAD_Y;
        int yy = yLocal - contentY + scrollY;
        if (yy < 0) return -1;
        return yy / ROW_H;
    }

    private int totalContentHeight() {
        int rows = flattenVisible(root).size();
        return rows * ROW_H;
    }

    private void clampScroll() {
        int total = totalContentHeight();
        int contentY = HEADER_H + PAD_Y;
        int maxScroll = Math.max(0, total - (ph - contentY - PAD_Y));
        if (scrollY > maxScroll) scrollY = maxScroll;
        if (scrollY < 0) scrollY = 0;
    }

    private void markDirty() {
        dirty = true;
        if (listener != null) listener.requestRepaint();
    }

    private List<Row> flattenVisible(Node root) {
        List<Row> out = new ArrayList<>();
        if (root == null) return out;
        flattenRec(root, 0, out);
        return out;
    }
    private void flattenRec(Node n, int depth, List<Row> out) {
        out.add(new Row(n, depth));
        if (n.dir && n.expanded) {
            if (!n.loaded) loadChildren(n);
            for (int i = 0; i < n.children.size(); i++) {
                flattenRec(n.children.get(i), depth + 1, out);
            }
        }
    }

    private void loadChildren(Node n) {
        if (!n.dir) { n.loaded = true; return; }
        File[] fs = n.file.listFiles();
        n.children.clear();
        if (fs != null) {
            List<Node> tmp = new ArrayList<>(fs.length);
            for (File f : fs) {
                String name = f.getName();
                if (".".equals(name) || "..".equals(name)) continue;
                tmp.add(new Node(f));
            }
            Collections.sort(tmp, new Comparator<Node>() {
                @Override public int compare(Node a, Node b) {
                    if (a.dir != b.dir) return a.dir ? -1 : 1;
                    String na = a.file.getName().toLowerCase();
                    String nb = b.file.getName().toLowerCase();
                    return na.compareTo(nb);
                }
            });
            n.children.addAll(tmp);
        }
        n.loaded = true;
    }

    // Drawing icons/chevrons in-panel (absolute coords)
    private void drawArrow(SBGraphics2D g, int x, int y, boolean expanded) {
        g.setColor(COL_ICON);
        if (expanded) {
            // down chevron
            g.drawLine(x + 1, y + 2, x + ARROW_W/2,     y + ARROW_H - 2);
            g.drawLine(x + ARROW_W - 1, y + 2, x + ARROW_W/2, y + ARROW_H - 2);
        } else {
            // right chevron
            g.drawLine(x + 2, y + 1, x + ARROW_W - 2, y + ARROW_H/2);
            g.drawLine(x + 2, y + ARROW_H - 1, x + ARROW_W - 2, y + ARROW_H/2);
        }
    }

    private void drawFileIcon(SBGraphics2D g, int x, int y, boolean folder) {
        g.setColor(COL_ICON);
        if (folder) {
            // simple folder: tab + body
            int tabW = 6;
            g.drawRect(x, y + 3, ICON_W, ICON_H - 3);
            g.drawLine(x + 1, y + 3, x + tabW, y + 3);
            g.drawLine(x + tabW, y + 3, x + tabW, y + 1);
            g.drawLine(x + tabW, y + 1, x + tabW + 4, y + 1);
            g.drawLine(x + tabW + 4, y + 1, x + tabW + 4, y + 3);
        } else {
            // simple file: rectangle with folded corner
            g.drawRect(x, y, ICON_W, ICON_H);
            g.drawLine(x + ICON_W - 4, y, x + ICON_W, y + 4); // dog-ear
            g.drawLine(x + ICON_W - 4, y, x + ICON_W - 4, y + 4);
            g.drawLine(x + ICON_W - 4, y + 4, x + ICON_W, y + 4);
        }
    }

    private void toggleNode(Node n) {
        if (!n.dir) return;
        if (!n.loaded) loadChildren(n);
        n.expanded = !n.expanded;
        clampScroll();
        markDirty();
    }

    private void select(Node n) {
        if (selected != n) {
            selected = n;
            if (listener != null) listener.onSelect(n.file);
            markDirty();
        }
    }

    private void open(Node n) {
        if (listener != null) listener.onOpen(n.file);
    }
    
}
