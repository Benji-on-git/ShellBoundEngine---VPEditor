package com.daddyzilla.sbengine.sbcore.userinterface.hud;

import com.daddyzilla.sbengine.sbcore.helpers.coreutils.HudBarUtils;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.userinterface.toggles.ToggleBase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Minimal, headless HUD bar that arranges ToggleBase items in a single row,
 * draws chrome, and forwards mouse events. Uses HudBarUtils for all heavy lifting.
 */
public final class HudBar {

    // ---- Bar geometry/state ----------------------------------------------------
    private int x, y, w, h;
    private boolean dirty = true;

    // ---- Chrome config (ARGB) --------------------------------------------------
    private int bgColor     = 0xCC1E1E1E;  // semi-opaque dark
    private int strokeColor = 0xFF2E2E2E;  // outline
    private int corner      = 10;

    // ---- Layout config ---------------------------------------------------------
    private int padX   = 10;   // inner horizontal padding
    private int padY   = 6;    // inner vertical padding (top/bottom)
    private int gapX   = 8;    // space between toggles
    private int minW   = 32;   // min toggle width
    private int maxW   = 240;  // max toggle width

    private final List<ToggleBase> toggles = new ArrayList<>();

    public HudBar() {}

    // ---------------------------------------------------------------------------
    // Public API expected by callers (fixes "undefined for type HudBarJava")
    // ---------------------------------------------------------------------------

    public void setBounds(int x, int y, int w, int h) {
        if (w < 1) w = 1;
        if (h < 1) h = 1;
        boolean changed = (this.x != x) || (this.y != y) || (this.w != w) || (this.h != h);
        this.x = x; this.y = y; this.w = w; this.h = h;
        if (changed) {
            layout();
            dirty = true;
        }
    }

    /** Add a toggle to the bar (left-to-right). */
    public void addToggle(ToggleBase t) {
        if (t == null) return;
        toggles.add(t);
        layout();
        dirty = true;
    }

    /** Optional bulk add. */
    public void addToggles(List<? extends ToggleBase> more) {
        if (more == null || more.isEmpty()) return;
        toggles.addAll(more);
        layout();
        dirty = true;
    }

    /** Read-only view of current toggles. */
    public List<ToggleBase> getToggles() {
        return Collections.unmodifiableList(toggles);
    }

    /** Returns true if the bar or any contained toggle wants a redraw. */
    public boolean isDirty() {
        return dirty || HudBarUtils.anyDirty(toggles);
    }

    /** Clear local + toggle dirty flags. Call after a successful draw. */
    public void clearDirty() {
        dirty = false;
        HudBarUtils.clearDirty(toggles);
    }

    /** Draw the HUD bar and its toggles into the given backbuffer. */
    public void draw(SBRawImage dst) {
        if (dst == null) return;

        // chrome background
        HudBarUtils.drawBarBackground(dst, x, y, w, h, bgColor, strokeColor, corner);

        // lay out every draw in case the consumer changed fonts/height externally
        layout();

        // draw toggles
        HudBarUtils.drawToggles(dst, toggles);

        // reset dirty flags
        clearDirty();
    }

    // ---------------------------------------------------------------------------
    // Mouse routing (screen-space)
    // ---------------------------------------------------------------------------

    public void onMouseMove(int mx, int my) {
        if (!inside(mx, my)) {
            // clear hover on all toggles
            HudBarUtils.routeMouseMove(toggles, Integer.MIN_VALUE, Integer.MIN_VALUE);
            return;
        }
        HudBarUtils.routeMouseMove(toggles, mx, my);
    }

    /** button: 0=left, 1=right, 2=middle */
    public void onMouseDown(int mx, int my, int button) {
        if (!inside(mx, my)) return;
        if (HudBarUtils.routeMouseDown(toggles, mx, my, button)) {
            dirty = true;
        }
    }

    public void onMouseUp(int mx, int my, int button) {
        if (!inside(mx, my)) return;
        if (HudBarUtils.routeMouseUp(toggles, mx, my, button)) {
            dirty = true;
        }
    }

    /** Preferred signature used by some shells. */
    public void onMouseScroll(int mx, int my, int deltaY) {
        if (!inside(mx, my)) return;
        if (HudBarUtils.routeMouseScroll(toggles, mx, my, deltaY)) {
            dirty = true;
        }
    }

    /** Convenience overload if your caller only passes delta. */
    public void onMouseScroll(int deltaY) {
        // no position context; do nothing
    }

    // ---------------------------------------------------------------------------
    // Layout
    // ---------------------------------------------------------------------------

    private void layout() {
        if (w <= 0 || h <= 0) return;
        int contentX = x + padX;
        int contentY = y + padY;
        int contentH = Math.max(1, h - padY * 2);
        HudBarUtils.layoutRow(toggles, contentX, contentY, contentH, gapX, minW, maxW);
    }

    private boolean inside(int px, int py) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    // ---------------------------------------------------------------------------
    // Optional style setters (use if you want to skin the HUD at runtime)
    // ---------------------------------------------------------------------------

    public HudBar setColors(int bgARGB, int strokeARGB) {
        this.bgColor = bgARGB;
        this.strokeColor = strokeARGB;
        this.dirty = true;
        return this;
    }

    public HudBar setCornerRadius(int r) {
        this.corner = Math.max(0, r);
        this.dirty = true;
        return this;
    }

    public HudBar setPadding(int padX, int padY) {
        this.padX = Math.max(0, padX);
        this.padY = Math.max(0, padY);
        this.dirty = true;
        return this;
    }

    public HudBar setGap(int gapX) {
        this.gapX = Math.max(0, gapX);
        this.dirty = true;
        return this;
    }

    public HudBar setToggleWidthClamp(int minW, int maxW) {
        this.minW = Math.max(1, minW);
        this.maxW = Math.max(this.minW, maxW);
        this.dirty = true;
        return this;
    }

    // ---------------------------------------------------------------------------
    // Simple accessors (handy for shells)
    // ---------------------------------------------------------------------------

    public int getX() { return x; }
    public int getY() { return y; }
    public int getW() { return w; }
    public int getH() { return h; }
}
