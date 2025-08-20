package com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.Renderable;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages viewport layers: order, visibility, merge, rename, etc. (AWT-free)
 */
public class CoreLayerManager {

    private final List<CoreLayerContract> layers = new ArrayList<>();
    private CoreLayerContract activeLayer;

    // Default dark gray (60,60,60)
    private int viewportBgARGB = 0xFF3C3C3C;

    /* === LAYER CRUD === */
    public void addLayer(CoreLayerContract l) {
        if (l == null) return;
        layers.add(l);
        if (activeLayer == null) activeLayer = l;
    }

    public void removeLayer(CoreLayerContract l) {
        if (l == null) return;
        layers.remove(l);
        if (activeLayer == l)
            activeLayer = layers.isEmpty() ? null : layers.get(layers.size() - 1);
    }

    public CoreLayer createLayer(String name) {
        CoreLayer l = new CoreLayer(name, 0x00000000); // Transparent background
        addLayer(l);
        return l;
    }

    public CoreLayerContract addAlphaLayerAbove(CoreLayerContract ref, String name) {
        CoreLayer alpha = new CoreLayer(name, 0x00000000);
        int pos = Math.max(0, idx(ref));
        layers.add(layers.size() - 1 - pos, alpha);
        requestRepaint();
        return alpha;
    }

    private int idx(CoreLayerContract l) {
        return layers.indexOf(l);
    }

    /* === POP-UP UI HANDLERS === */

    public void renameLayer(String oldName, String newName) {
        if (newName == null || newName.trim().isEmpty()) return;

        for (CoreLayerContract l : layers) {
            if (l.getName().equalsIgnoreCase(oldName) && l instanceof CoreLayer d) {
                d.setName(newName.trim());
                d.markThumbnailDirty();
                break;
            }
        }
        refreshAllThumbnails();
        requestRepaint();
    }

    public void deleteLayer(CoreLayerContract l) {
        removeLayer(l);
        requestRepaint();
    }

    public void mergeDown(CoreLayerContract layer) {
        int i = idx(layer);
        if (i < 0 || i >= layers.size() - 1) return;
        CoreLayerContract below = layers.get(i + 1);

        if (layer instanceof CoreLayer top && below instanceof CoreLayer bot) {
            mergeContent(top, bot);
            deleteLayer(top);
            bot.markThumbnailDirty();
        }
    }

    public void mergeVisible() {
        List<CoreLayerContract> vis = new ArrayList<>();
        for (CoreLayerContract l : layers)
            if (l.isVisible()) vis.add(l);

        if (vis.size() < 2) return;

        CoreLayer merged = new CoreLayer("Merged", viewportBgARGB);
        for (CoreLayerContract l : vis)
            if (l instanceof CoreLayer d) mergeContent(d, merged);

        int insertAt = idx(vis.get(0));
        layers.removeAll(vis);
        layers.add(insertAt, merged);
        activeLayer = merged;
        merged.markThumbnailDirty();
        requestRepaint();
    }

    private static void mergeContent(CoreLayer src, CoreLayer dst) {
        // Tiles
        for (var e : src.getTileLayer().getAllTiles().entrySet()) {
            CoreTileLayer.TileCoord p = e.getKey();
            dst.getTileLayer().setTile(p.x, p.y, e.getValue());
        }

        // Renderables (shallow merge; avoid dupes)
        for (Renderable r : src.getElements())
            if (!dst.getElements().contains(r))
                dst.addRenderable(r);
    }

    /* === ORDER / ACTIVE === */

    public List<CoreLayerContract> getUserLayers() {
        List<CoreLayerContract> out = new ArrayList<>();
        for (CoreLayerContract l : layers)
            if (!l.isSystemLayer()) out.add(l);
        return out;
    }

    public List<CoreLayerContract> getSystemLayers() {
        List<CoreLayerContract> out = new ArrayList<>();
        for (CoreLayerContract l : layers)
            if (l.isSystemLayer()) out.add(l);
        return out;
    }

    /** System layers first, then user layers, preserves current internal order. */
    public List<CoreLayerContract> getRenderOrder() {
        List<CoreLayerContract> out = new ArrayList<>();
        for (CoreLayerContract l : layers)
            if (l.isSystemLayer()) out.add(l);
        for (CoreLayerContract l : layers)
            if (!l.isSystemLayer()) out.add(l);
        return out;
    }

    public CoreLayerContract getActiveLayer() {
        return activeLayer;
    }

    public void setActiveLayer(String name) {
        CoreLayerContract old = activeLayer;
        for (CoreLayerContract l : layers)
            if (l.getName().equalsIgnoreCase(name)) {
                activeLayer = l;
                break;
            }
        if (old instanceof CoreLayer d) d.markThumbnailDirty();
        requestRepaint();
    }

    public void moveLayerUp(CoreLayerContract l) {
        int i = idx(l);
        if (i > 0) {
            Collections.swap(layers, i, i - 1);
            requestRepaint();
        }
    }

    public void moveLayerDown(CoreLayerContract l) {
        int i = idx(l);
        if (i >= 0 && i < layers.size() - 1) {
            Collections.swap(layers, i, i + 1);
            requestRepaint();
        }
    }

    /* === RENDER ALL === */

    public void renderAll(SBGraphics2D g, CoreCameraContract cam) {
        for (CoreLayerContract l : layers)
            if (l.isVisible()) l.renderRaw(g, cam);
    }

    /* === THUMBNAIL / BACKGROUND === */

    public void setViewportBackgroundARGB(int argb) {
        viewportBgARGB = argb;
        for (CoreLayerContract l : layers)
            if (l instanceof CoreLayer d)
                d.setBackgroundARGB(argb);
        requestRepaint();
    }

    @Deprecated
    public void setViewportBackground(java.awt.Color c) {
        if (c == null) return;
        int argb = (c.getAlpha() << 24) | (c.getRed() << 16) | (c.getGreen() << 8) | c.getBlue();
        setViewportBackgroundARGB(argb);
    }

    public void refreshAllThumbnails() {
        for (CoreLayerContract l : layers)
            if (l instanceof CoreLayer d)
                d.markThumbnailDirty();
    }

    public void requestRepaint() {
        // Hook for UI system
    }
}
