package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpoverlays.GridSettings;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBRawImage;

import java.util.Collections;
import java.util.List;

/**
 * Global editor grid/axes layer.
 * - System layer: hidden from UI panels (isSystemLayer() == true)
 * - Permanently locked: tools must ignore it (isLocked() == true)
 * - AWT-free, uses SBGraphics2D
 *
 * NOTE: Only changes vs your original:
 *   - colors are read from GridSettings
 *   - grid/axis pixel thickness are read from GridSettings
 *   Everything else (math, flow, blend behavior) unchanged.
 */
public final class GridLayer implements VPLayer {

    private final String name;
    private boolean visible = true;

    private final GridSettings settings;
    private int backgroundARGB;          // viewport background (clears first)

    // thumbnail-dirty bookkeeping
    private boolean thumbDirty = true;

    public GridLayer(String name, GridSettings settings, int backgroundARGB) {
        this.name = (name != null ? name : "GridLayer");
        this.settings = settings;
        this.backgroundARGB = backgroundARGB;
    }

    /* ===== Engine-native render ===== */

    @Override
    public void renderRaw(SBGraphics2D g, Camera cam) {
        // Clear BG
        g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE)
         .setColor(backgroundARGB)
         .fillRect(0, 0, g.width(), g.height());

        drawGrid(g, cam, settings);
    }

    /* ===== Thumbnails ===== */

    @Override
    public SBRawImage generateThumbnailRaw(int size) {
        int s = Math.max(1, size);
        SBRawImage img = new SBRawImage(s, s, backgroundARGB);
        SBGraphics2D g = img.createGraphics();

        // Tiny camera centered at origin
        Camera cam = new Camera();
        cam.setZoom(1.0f);
        cam.setPosition(0f, 0f);
        cam.setViewportSize(s, s);

        drawGrid(g, cam, settings);
        thumbDirty = false;
        return img;
    }

    @Override public boolean isThumbnailDirty() { return thumbDirty; }
    @Override public void markThumbnailDirty()  { thumbDirty = true; }
    @Override public void clearThumbnailDirty() { thumbDirty = false; }

    /* ===== Metadata / layer contract ===== */

    @Override public String getName() { return name; }
    @Override public boolean isVisible() { return visible; }
    @Override public void setVisible(boolean v) { visible = v; markThumbnailDirty(); }

    /** No content list for this base layer; keep empty. */
    @Override public List<Renderable> getElements() { return Collections.emptyList(); }

    /** System layer: hidden from layer panel and non-reorderable. */
    @Override public boolean isSystemLayer() { return true; }

    /** Always locked: tools/hit-tests must ignore it. */
    @Override public boolean isLocked() { return true; }
    @Override public void setLocked(boolean ignored) { /* no-op: stays locked */ }

    /** Fully opaque grid/axes; pipeline can still composite if desired. */
    @Override public float getOpacity() { return 1.0f; }
    @Override public void setOpacity(float a) { /* no-op for grid */ }

    public void setBackgroundARGB(int argb) {
        this.backgroundARGB = argb;
        markThumbnailDirty();
    }

    @Override
    public VPLayer duplicate(String newName) {
        GridLayer copy = new GridLayer(newName != null ? newName : name, settings, backgroundARGB);
        copy.visible = this.visible;
        copy.thumbDirty = true;
        return copy;
    }

    /* ===== Internal drawing (unchanged math; colors + thickness from settings) ===== */

    private static void drawGrid(SBGraphics2D g, Camera cam, GridSettings s) {
        if ((!s.enabled) && (!s.showAxis)) return;

        final int screenW = g.width();
        final int screenH = g.height();
        if (screenW <= 0 || screenH <= 0) return;

        final float z  = cam.getZoom();
        final float cx = cam.getX();
        final float cy = cam.getY();

        // Visible world rect (centered camera)
        final float worldW = screenW / z;
        final float worldH = screenH / z;
        final float worldL = cx - worldW * 0.5f;
        final float worldT = cy - worldH * 0.5f;
        final float worldR = cx + worldW * 0.5f;
        final float worldB = cy + worldH * 0.5f;

        // Axis screen positions (snap like axis code)
        final int axisX = (int)Math.floor((0f - cx) * z + screenW * 0.5f + 1e-4f);
        final int axisY = (int)Math.floor((0f - cy) * z + screenH * 0.5f + 1e-4f);

        // Clamp thickness (avoid 0 or negatives)
        final int gridPx = Math.max(1, s.gridPixelThickness);
        final int axisPx = Math.max(1, s.axisPixelThickness);

        // ---- GRID LINES (world-stepped; no dynamic stride solver) ----
        if (s.enabled && s.gridSize > 0f) {
            // Blend mode/color from settings (alpha respected by pipeline compositing order)
            g.setBlendMode(s.blendModeGrid).setColor(s.colorMinor);

            final float baseStepWorld = s.gridSize;
            final float baseStepPx    = baseStepWorld * z;

            // Keep on-screen spacing roughly stable by drawing every k-th line when zoomed out
            final float targetPx = 8f;
            int k = (baseStepPx >= targetPx) ? 1 : Math.max(1, (int)Math.ceil(targetPx / baseStepPx));
            final float stepWorld = baseStepWorld * k;

            // First lines inside/just before the view
            final float firstWX = (float)Math.floor(worldL / stepWorld) * stepWorld;
            final float firstWY = (float)Math.floor(worldT / stepWorld) * stepWorld;

            // Vertical lines
            for (float xw = firstWX; xw <= worldR; xw += stepWorld) {
                int sx = (int)Math.round((xw - cx) * z + screenW * 0.5f);
                if (sx < 0 || sx >= screenW) continue;
                if (sx >= axisX && sx < axisX + axisPx) continue; // avoid drawing under axis width
                g.fillRect(sx, 0, gridPx, screenH);               // thickness from settings
            }

            // Horizontal lines
            for (float yw = firstWY; yw <= worldB; yw += stepWorld) {
                int sy = (int)Math.round((yw - cy) * z + screenH * 0.5f);
                if (sy < 0 || sy >= screenH) continue;
                if (sy >= axisY && sy < axisY + axisPx) continue; // avoid drawing under axis height
                g.fillRect(0, sy, screenW, gridPx);               // thickness from settings
            }
        }

        // ---- AXES on top (colors + blend from settings; thickness from settings) ----
        if (s.showAxis) {
            g.setBlendMode(s.blendModeAxes);
            // Y-axis (vertical line) uses colorAxisY
            if (axisX >= 0 && axisX < screenW) {
                g.setColor(s.colorAxisY);
                g.fillRect(axisX, 0, axisPx, screenH);
            }
            // X-axis (horizontal line) uses colorAxisX
            if (axisY >= 0 && axisY < screenH) {
                g.setColor(s.colorAxisX);
                g.fillRect(0, axisY, screenW, axisPx);
            }

            // Center dot
            g.setColor(s.colorOrigin);
            int half = s.originDotSize / 2;
            g.fillRect(axisX - half, axisY - half, s.originDotSize, s.originDotSize);
        }
    }
}
