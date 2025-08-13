package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpoverlays.GridSettings;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.Collections;
import java.util.List;

/**
 * Global editor grid/axes layer (system/locked).
 * Background is handled by the pipeline's BackgroundRenderer.
 */
public final class GridLayer implements VPLayer {

    private final String name;
    private boolean visible = true;

    private final GridSettings settings;
    private int backgroundARGB;          // still used for thumbnails

    private boolean thumbDirty = true;

    public GridLayer(String name, GridSettings settings, int backgroundARGB) {
        this.name = (name != null ? name : "GridLayer");
        this.settings = settings;
        this.backgroundARGB = backgroundARGB;
    }

    /* ===== Engine-native render ===== */
    @Override
    public void renderRaw(SBGraphics2D g, Camera cam) {
        // DO NOT clear here; BackgroundRenderer should have already cleared.
        // Just draw grid & axes.
        drawGrid(g, cam, settings);
    }

    /* ===== Thumbnails ===== */
    @Override
    public SBRawImage generateThumbnailRaw(int size) {
        int s = Math.max(1, size);
        SBRawImage img = new SBRawImage(s, s, backgroundARGB);
        SBGraphics2D g = img.createGraphics();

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

    @Override public List<Renderable> getElements() { return Collections.emptyList(); }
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
    public VPLayer duplicate(String newName) {
        GridLayer copy = new GridLayer(newName != null ? newName : name, settings, backgroundARGB);
        copy.visible = this.visible;
        copy.thumbDirty = true;
        return copy;
    }

    /* ===== Internal drawing ===== */
    private static void drawGrid(SBGraphics2D g, Camera cam, GridSettings s) {
        if ((!s.enabled) && (!s.showAxis)) return;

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

        final int gridPx = Math.max(1, s.gridPixelThickness);
        final int axisPx = Math.max(1, s.axisPixelThickness);

        if (s.enabled && s.gridSize > 0f) {
            g.setBlendMode(s.blendModeGrid).setColor(s.colorMinor);

            final float baseStepWorld = s.gridSize;
            final float baseStepPx    = baseStepWorld * z;
            final float targetPx      = 8f;
            int k = (baseStepPx >= targetPx) ? 1 : Math.max(1, (int)Math.ceil(targetPx / baseStepPx));
            final float stepWorld = baseStepWorld * k;

            final float firstWX = (float)Math.floor(worldL / stepWorld) * stepWorld;
            final float firstWY = (float)Math.floor(worldT / stepWorld) * stepWorld;

            for (float xw = firstWX; xw <= worldR; xw += stepWorld) {
                int sx = (int)Math.round((xw - cx) * z + screenW * 0.5f);
                if (sx < 0 || sx >= screenW) continue;
                if (sx >= axisX && sx < axisX + axisPx) continue;
                g.fillRect(sx, 0, gridPx, screenH);
            }
            for (float yw = firstWY; yw <= worldB; yw += stepWorld) {
                int sy = (int)Math.round((yw - cy) * z + screenH * 0.5f);
                if (sy < 0 || sy >= screenH) continue;
                if (sy >= axisY && sy < axisY + axisPx) continue;
                g.fillRect(0, sy, screenW, gridPx);
            }
        }

        if (s.showAxis) {
            g.setBlendMode(s.blendModeAxes);
            if (axisX >= 0 && axisX < screenW) {
                g.setColor(s.colorAxisY);
                g.fillRect(axisX, 0, axisPx, screenH);
            }
            if (axisY >= 0 && axisY < screenH) {
                g.setColor(s.colorAxisX);
                g.fillRect(0, axisY, screenW, axisPx);
            }
            g.setColor(s.colorOrigin);
            int half = Math.max(1, s.originDotSize) / 2;
            g.fillRect(axisX - half, axisY - half, Math.max(1, s.originDotSize), Math.max(1, s.originDotSize));
        }
    }
}
