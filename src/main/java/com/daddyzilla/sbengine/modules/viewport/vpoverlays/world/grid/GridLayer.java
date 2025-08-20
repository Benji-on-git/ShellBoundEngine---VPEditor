package com.daddyzilla.sbengine.modules.viewport.vpoverlays.world.grid;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;
import com.daddyzilla.sbengine.modules.viewport.vpsettings.grid.GridConfig;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.Collections;
import java.util.List;

/**
 * Global editor grid/axes layer (system/locked).
 * Background is handled by the pipeline's BackgroundRenderer.
 *
 * NOTE: Uses GridConfig (logic) + GridStyle (visuals).
 */
public final class GridLayer implements CoreLayerContract {

    private String name; // Changed from final to allow setName()
    private boolean visible = true;

    private final GridConfig config;   // was "settings"
    private final GridStyle  style;    // NEW: holds colors, thickness, blend modes

    private int backgroundARGB;        // still used for thumbnails
    private boolean thumbDirty = true;

    // Backward-compatible ctor: if callers pass only GridConfig, use default style.
    public GridLayer(String name, GridConfig config, int backgroundARGB) {
        this(name, config, new GridStyle(), backgroundARGB);
    }

    public GridLayer(String name, GridConfig config, GridStyle style, int backgroundARGB) {
        this.name = (name != null ? name : "GridLayer");
        this.config = config != null ? config : new GridConfig();
        this.style = style != null ? style : new GridStyle();
        this.backgroundARGB = backgroundARGB;
    }

    /* ===== Engine-native render ===== */
    @Override
    public void renderRaw(SBGraphics2D g, CoreCameraContract camera) {
        // DO NOT clear here; BackgroundRenderer should have already cleared.
        drawGrid(g, camera, config, style);
    }

    /* ===== Thumbnails ===== */
    @Override
    public SBRawImage generateThumbnailRaw(int size) {
        int s = Math.max(1, size);
        SBRawImage img = new SBRawImage(s, s, backgroundARGB);
        SBGraphics2D g = img.createGraphics();

        CoreCameraContract cam = new CoreCameraImpl();
        cam.setZoom(1.0f);
        cam.setPosition(0f, 0f);
        cam.setViewportSize(s, s);

        drawGrid(g, cam, config, style);
        thumbDirty = false;
        return img;
    }

    @Override public boolean isThumbnailDirty() { return thumbDirty; }
    @Override public void markThumbnailDirty()  { thumbDirty = true; }
    @Override public void clearThumbnailDirty() { thumbDirty = false; }

    /* ===== Metadata / layer contract ===== */
    @Override public String getName() { return name; }
    
    // NEW: Implement setName method
    @Override
    public void setName(String newName) {
        if (newName != null && !newName.trim().isEmpty()) {
            this.name = newName.trim();
            markThumbnailDirty();
        }
    }
    
    @Override public boolean isVisible() { return visible; }
    @Override public void setVisible(boolean v) { visible = v; markThumbnailDirty(); }

    @Override public List<CoreRenderable2D> getElements() { return Collections.emptyList(); }
    
    // NEW: Implement element management methods (no-op for system grid layer)
    @Override
    public void addElement(CoreRenderable2D element) {
        // Grid layer is a system layer - doesn't support adding elements
        // Could throw UnsupportedOperationException or just do nothing
    }
    
    @Override
    public void removeElement(CoreRenderable2D element) {
        // Grid layer is a system layer - doesn't support removing elements
    }
    
    @Override
    public void clearElements() {
        // Grid layer is a system layer - doesn't support clearing elements
    }
    
    @Override public boolean isSystemLayer() { return true; }
    @Override public boolean isLocked() { return true; }
    @Override public void setLocked(boolean ignored) { /* no-op */ }

    @Override public float getOpacity() { return 1.0f; }
    @Override public void setOpacity(float a) { /* no-op */ }

    public void setBackgroundARGB(int argb) {
        this.backgroundARGB = argb;
        markThumbnailDirty();
    }

    @Override
    public CoreLayerContract duplicate(String newName) {
        GridLayer copy = new GridLayer(newName != null ? newName : name, config, style, backgroundARGB);
        copy.visible = this.visible;
        copy.thumbDirty = true;
        return copy;
    }

    /* ===== Internal drawing ===== */
    private static void drawGrid(SBGraphics2D g, CoreCameraContract cam, GridConfig c, GridStyle st) {
        if ((!c.enabled) && (!c.showAxis)) return;

        final int screenW = g.width();
        final int screenH = g.height();
        if (screenW <= 0 || screenH <= 0) return;

        final float z  = cam.getZoom();
        final float cx = cam.getX();
        final float cy = cam.getY();

        final float worldW = screenW / z;
        final float worldH = screenH / z;
        final float worldL = cx - worldW * 0.5f;
        final float worldT = cy - worldH * 0.5f;
        final float worldR = cx + worldW * 0.5f;
        final float worldB = cy + worldH * 0.5f;

        final int axisX = (int)Math.floor((0f - cx) * z + screenW * 0.5f + 1e-4f);
        final int axisY = (int)Math.floor((0f - cy) * z + screenH * 0.5f + 1e-4f);

        final int gridPx = Math.max(1, st.gridPixelThickness);
        final int axisPx = Math.max(1, st.axisPixelThickness);

        if (c.enabled && c.gridSize > 0f) {
            g.setBlendMode(st.blendModeGrid).setColor(st.colorMinor);

            final float baseStepWorld = c.gridSize;
            final float baseStepPx    = baseStepWorld * z;
            final float targetPx      = 8f;
            int k = (baseStepPx >= targetPx) ? 1 : Math.max(1, (int)Math.ceil(targetPx / baseStepPx));
            final float stepWorld = baseStepWorld * k;

            final float firstWX = (float)Math.floor(worldL / stepWorld) * stepWorld;
            final float firstWY = (float)Math.floor(worldT / stepWorld) * stepWorld;

            for (float xw = firstWX; xw <= worldR; xw += stepWorld) {
                int sx = (int)Math.round((xw - cx) * z + screenW * 0.5f);
                if (sx < 0 || sx >= screenW) continue;
                if (c.skipGridOnAxes && sx >= axisX && sx < axisX + axisPx) continue;
                g.fillRect(sx, 0, gridPx, screenH);
            }
            for (float yw = firstWY; yw <= worldB; yw += stepWorld) {
                int sy = (int)Math.round((yw - cy) * z + screenH * 0.5f);
                if (sy < 0 || sy >= screenH) continue;
                if (c.skipGridOnAxes && sy >= axisY && sy < axisY + axisPx) continue;
                g.fillRect(0, sy, screenW, gridPx);
            }
        }

        if (c.showAxis) {
            g.setBlendMode(st.blendModeAxes);
            if (axisX >= 0 && axisX < screenW) {
                g.setColor(st.colorAxisY);
                g.fillRect(axisX, 0, axisPx, screenH);
            }
            if (axisY >= 0 && axisY < screenH) {
                g.setColor(st.colorAxisX);
                g.fillRect(0, axisY, screenW, axisPx);
            }
            g.setColor(st.colorOrigin);
            int size = Math.max(1, st.originDotSize);
            int half = size / 2;
            g.fillRect(axisX - half, axisY - half, size, size);
        }
    }
}