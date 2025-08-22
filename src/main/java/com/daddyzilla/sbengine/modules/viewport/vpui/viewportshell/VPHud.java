package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasMode;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.lang.reflect.Method;

/**
 * Viewport HUD that prefers sbcore's HudBar implementation if present.
 * If not present or incompatible, falls back to a simple headless HUD.
 */
public final class VPHud {

    // === public listener API ===
    public interface Listener {
        void onCanvasModeSelected(CanvasMode mode);
        void onToggleGrid(boolean enabled);
        void onToggleSnap(boolean enabled);
        void onZoomToFit();
    }

    private final Listener listener;

    // Preferred (reflection) sbcore HudBar if available
    private Object sbcoreHud;          // instance of com.daddyzilla.sbengine.sbcore.ui.HudBar
    private Method mSetPos, mSetSize, mDraw, mContains, mMouseDown;
    private Method mAddButton, mAddToggle, mSetLabel, mSetToggleState;

    // State (for fallback + sync to sbcore HUD if methods exist)
    private int x, y, w, h;
    private CanvasMode mode = CanvasMode.TILED;
    private boolean grid = false;
    private boolean snap = false;

    // --- Fallback (simple headless HUD) ---
    private final SimpleHud fallback = new SimpleHud();

    public VPHud(Listener listener) {
        this.listener = listener;
        tryInitSbcoreHud();
        // Register our controls on whichever HUD is active
        registerControls();
    }

    public void setPosition(int x, int y) {
        this.x = x; this.y = y;
        if (sbcoreHud != null && mSetPos != null) {
            safeInvoke(mSetPos, sbcoreHud, x, y);
        } else {
            fallback.setPosition(x, y);
        }
    }

    public void setSize(int width, int height) {
        this.w = Math.max(1, width);
        this.h = Math.max(24, height);
        if (sbcoreHud != null && mSetSize != null) {
            safeInvoke(mSetSize, sbcoreHud, this.w, this.h);
        } else {
            fallback.setSize(this.w, this.h);
        }
        layoutOrSyncLabels();
    }

    public void setMode(CanvasMode m) {
        if (m == null) return;
        this.mode = m;
        layoutOrSyncLabels();
    }

    public void setGrid(boolean v) {
        this.grid = v;
        syncToggle("Grid", v);
    }

    public void setSnap(boolean v) {
        this.snap = v;
        syncToggle("Snap", v);
    }

    public void draw(SBRawImage dst) {
        if (sbcoreHud != null && mDraw != null) {
            safeInvoke(mDraw, sbcoreHud, dst);
        } else {
            fallback.draw(dst, mode, grid, snap);
        }
    }

    /** Returns true if the HUD handled the click. Left button = 0. */
    public boolean onMouseDown(int mx, int my, int button) {
        if (sbcoreHud != null && mMouseDown != null && contains(mx, my)) {
            Object result = safeInvoke(mMouseDown, sbcoreHud, mx, my, button);
            return result instanceof Boolean && (Boolean) result;
        }
        // fallback
        return fallback.onMouseDown(mx, my, button, listener, this);
    }

    public boolean contains(int mx, int my) {
        if (sbcoreHud != null && mContains != null) {
            Object r = safeInvoke(mContains, sbcoreHud, mx, my);
            return r instanceof Boolean && (Boolean) r;
        }
        return fallback.contains(mx, my);
    }

    // ---------- internals ----------

    private void tryInitSbcoreHud() {
        try {
            // Adjust this FQCN if your sbcore HudBar lives elsewhere
            Class<?> cls = Class.forName("com.daddyzilla.sbengine.sbcore.ui.HudBar");
            sbcoreHud = cls.getConstructor().newInstance();

            // Common methods we’ll try to use if they exist:
            mSetPos   = find(cls, "setPosition", int.class, int.class);
            mSetSize  = find(cls, "setSize", int.class, int.class);
            mDraw     = find(cls, "draw", SBRawImage.class);
            mContains = find(cls, "contains", int.class, int.class);
            mMouseDown= find(cls, "onMouseDown", int.class, int.class, int.class);

            // Optional API for declaring controls and setting labels/toggles
            mAddButton     = find(cls, "addButton", String.class, Runnable.class);
            mAddToggle     = find(cls, "addToggle", String.class, boolean.class, java.util.function.Consumer.class);
            mSetLabel      = find(cls, "setButtonLabel", String.class, String.class); // (id,label)
            mSetToggleState= find(cls, "setToggleState", String.class, boolean.class);

        } catch (Throwable ignore) {
            sbcoreHud = null;
        }
    }

    private static Method find(Class<?> c, String name, Class<?>... params) {
        try {
            Method m = c.getMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object safeInvoke(Method m, Object target, Object... args) {
        try { return m.invoke(target, args); } catch (Throwable ignore) { return null; }
    }

    /** Register our four controls on sbcore HUD if supported; else wire fallback. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void registerControls() {
        if (sbcoreHud != null) {
            boolean ok = true;
            // Canvas button: cycles between Tiled/Free
            if (mAddButton != null) {
                safeInvoke(mAddButton, sbcoreHud, "Canvas",
                        (Runnable) () -> {
                            setMode(mode == CanvasMode.TILED ? CanvasMode.FREEDRAW : CanvasMode.TILED);
                            if (listener != null) listener.onCanvasModeSelected(mode);
                        });
            } else ok = false;

            // Grid toggle
            if (mAddToggle != null) {
                safeInvoke(mAddToggle, sbcoreHud, "Grid", grid,
                        (java.util.function.Consumer<Boolean>) (v) -> {
                            grid = v;
                            if (listener != null) listener.onToggleGrid(v);
                        });
            } else ok = false;

            // Snap toggle
            if (mAddToggle != null) {
                safeInvoke(mAddToggle, sbcoreHud, "Snap", snap,
                        (java.util.function.Consumer<Boolean>) (v) -> {
                            snap = v;
                            if (listener != null) listener.onToggleSnap(v);
                        });
            } else ok = false;

            // Fit button
            if (mAddButton != null) {
                safeInvoke(mAddButton, sbcoreHud, "Fit",
                        (Runnable) () -> { if (listener != null) listener.onZoomToFit(); });
            } else ok = false;

            if (!ok) {
                // sbcore HudBar exists but doesn't expose the control-API we expect.
                // Fall back to simple HUD for safe functionality.
                sbcoreHud = null;
            }
        }

        if (sbcoreHud == null) {
            // init fallback defaults
            fallback.setPosition(x, y);
            fallback.setSize(w, h);
        }
    }

    /** Update button label/state if sbcore HUD exposes setters; else no-op. */
    private void layoutOrSyncLabels() {
        if (sbcoreHud != null) {
            if (mSetLabel != null) {
                String lbl = (mode == CanvasMode.TILED) ? "Canvas: Tiled" : "Canvas: Free";
                safeInvoke(mSetLabel, sbcoreHud, "Canvas", lbl);
            }
            syncToggle("Grid", grid);
            syncToggle("Snap", snap);
        }
    }

    private void syncToggle(String id, boolean value) {
        if (sbcoreHud != null && mSetToggleState != null) {
            safeInvoke(mSetToggleState, sbcoreHud, id, value);
        }
    }

    // ----------------- minimal headless fallback -----------------
    private static final class SimpleHud {
        private int x, y, w, h;
        private Rect rCanvas, rGrid, rSnap, rFit;
        private static final int R = 10, PAD = 8, BTN_H_MIN = 24;

        private static final class Rect {
            final int x,y,w,h;
            Rect(int x,int y,int w,int h){this.x=x;this.y=y;this.w=w;this.h=h;}
            boolean contains(int px,int py){return px>=x && px<x+w && py>=y && py<y+h;}
        }

        void setPosition(int x,int y){ this.x=x; this.y=y; layout(); }
        void setSize(int w,int h){ this.w=Math.max(1,w); this.h=Math.max(BTN_H_MIN,h); layout(); }

        void layout() {
            int pad = PAD;
            int bh = Math.max(BTN_H_MIN, h - pad*2);
            int cx = x + pad;
            int cy = y + pad;
            int btnW = 130, togW = 80, fitW = 64;

            rCanvas = new Rect(cx, cy, btnW, bh); cx += btnW + pad;
            rGrid   = new Rect(cx, cy, togW, bh); cx += togW + pad;
            rSnap   = new Rect(cx, cy, togW, bh); cx += togW + pad;
            rFit    = new Rect(cx, cy, fitW, bh);
        }

        boolean contains(int mx,int my){
            return mx>=x && mx<x+w && my>=y && my<y+h;
        }

        void draw(SBRawImage dst, CanvasMode mode, boolean grid, boolean snap) {
            SBGraphics2D g = dst.createGraphics();

            // bar background
            int bgX = x + 4, bgW = Math.max(1, w - 8);
            int bgY = y + 2, bgH = h - 4;
            g.setColor(0xCC1C1C1C).fillRoundRect(bgX, bgY, bgW, bgH, R, R);
            g.setColor(0x33FFFFFF).drawRoundRect(bgX, bgY, bgW, bgH, R, R);

            // buttons
            drawBtn(g, rCanvas, 0xFF2A2A2A, 0xFFFFFFFF, mode == CanvasMode.TILED ? "Canvas: Tiled" : "Canvas: Free");
            drawToggle(g, rGrid, grid, "Grid");
            drawToggle(g, rSnap, snap, "Snap");
            drawBtn(g, rFit, 0xFF2A2A2A, 0xFFFFFFFF, "Fit");
        }

        void drawBtn(SBGraphics2D g, Rect r, int bg, int fg, String label) {
            g.setColor(bg).fillRoundRect(r.x, r.y, r.w, r.h, R, R);
            g.setColor(0x44FFFFFF).drawRoundRect(r.x, r.y, r.w, r.h, R, R);
            int tx = r.x + 10;
            int ty = r.y + r.h/2 + 4;
            g.setColor(fg).drawString(label, tx, ty);
        }

        void drawToggle(SBGraphics2D g, Rect r, boolean on, String label) {
            int bg = on ? 0xFF3A6AF6 : 0xFF2A2A2A;
            drawBtn(g, r, bg, 0xFFFFFFFF, label);
        }

        boolean onMouseDown(int mx,int my,int button, Listener listener, VPHud hud){
            if (button != 0) return contains(mx,my);
            if (rCanvas.contains(mx,my)) {
                hud.setMode(hud.mode == CanvasMode.TILED ? CanvasMode.FREEDRAW : CanvasMode.TILED);
                if (listener != null) listener.onCanvasModeSelected(hud.mode);
                return true;
            }
            if (rGrid.contains(mx,my)) {
                hud.grid = !hud.grid;
                if (listener != null) listener.onToggleGrid(hud.grid);
                return true;
            }
            if (rSnap.contains(mx,my)) {
                hud.snap = !hud.snap;
                if (listener != null) listener.onToggleSnap(hud.snap);
                return true;
            }
            if (rFit.contains(mx,my)) {
                if (listener != null) listener.onZoomToFit();
                return true;
            }
            return contains(mx,my);
        }
    }
}
