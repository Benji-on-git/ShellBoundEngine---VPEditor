package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.modules.viewport.vptilemap.TileLayer;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Manages viewport layers: order, visibility, merge, rename, etc. (AWT-free) */
public class VPLayerManager {

    private final List<VPLayer> layers = new ArrayList<>();
    private VPLayer activeLayer;

    // Default dark gray (60,60,60)
    private int viewportBgARGB = 0xFF3C3C3C;

    /* === LAYER CRUD === */
    public void addLayer(VPLayer l) {
        if (l == null) return;
        layers.add(l);
        if (activeLayer == null) activeLayer = l;
    }

    public void removeLayer(VPLayer l) {
        if (l == null) return;
        layers.remove(l);
        if (activeLayer == l)
            activeLayer = layers.isEmpty() ? null : layers.get(layers.size() - 1);
    }

    public DefaultVPLayer createLayer(String name) {
        // Transparent bg so grid can show through wherever the user hasn't drawn
        DefaultVPLayer l = new DefaultVPLayer(name, 0x00000000);
        addLayer(l);
        return l;
    }

    public VPLayer addAlphaLayerAbove(VPLayer ref, String name) {
        DefaultVPLayer alpha = new DefaultVPLayer(name, 0x00000000);
        int pos = Math.max(0, idx(ref));
        layers.add(layers.size() - 1 - pos, alpha);
        requestRepaint();
        return alpha;
    }

    private int idx(VPLayer l) { return layers.indexOf(l); }

    /* === POP-UP UI HANDLERS === */

    public void renameLayer(String oldName, String newName) {
        if (newName == null || newName.trim().isEmpty()) return;

        for (VPLayer l : layers) {
            if (l.getName().equalsIgnoreCase(oldName) && l instanceof DefaultVPLayer d) {
                d.setName(newName.trim());
                d.markThumbnailDirty();
                break;
            }
        }
        refreshAllThumbnails();
        requestRepaint();
    }

    public void deleteLayer(VPLayer l) {
        removeLayer(l);
        requestRepaint();
    }

    public void mergeDown(VPLayer layer) {
        int i = idx(layer);
        if (i < 0 || i >= layers.size() - 1) return;
        VPLayer below = layers.get(i + 1);

        if (layer instanceof DefaultVPLayer top && below instanceof DefaultVPLayer bot) {
            mergeContent(top, bot);
            deleteLayer(top);
            bot.markThumbnailDirty();
        }
    }

    public void mergeVisible() {
        List<VPLayer> vis = new ArrayList<>();
        for (VPLayer l : layers) if (l.isVisible()) vis.add(l);
        if (vis.size() < 2) return;

        DefaultVPLayer merged = new DefaultVPLayer("Merged", viewportBgARGB);
        for (VPLayer l : vis)
            if (l instanceof DefaultVPLayer d) mergeContent(d, merged);

        int insertAt = idx(vis.get(0));
        layers.removeAll(vis);
        layers.add(insertAt, merged);
        activeLayer = merged;
        merged.markThumbnailDirty();
        requestRepaint();
    }

    private static void mergeContent(DefaultVPLayer src, DefaultVPLayer dst) {
        // Tiles
        for (var e : src.getTileLayer().getAllTiles().entrySet()) {
            TileLayer.TileCoord p = e.getKey();
            dst.getTileLayer().setTile(p.x, p.y, e.getValue());
        }
        // Renderables (shallow merge; avoid dupes)
        for (Renderable r : src.getElements())
            if (!dst.getElements().contains(r)) dst.addRenderable(r);
    }

    /* === ORDER / ACTIVE === */
    public List<VPLayer> getUserLayers() {
        List<VPLayer> out = new ArrayList<>();
        for (VPLayer l : layers) if (!l.isSystemLayer()) out.add(l);
        return out;
    }

    public List<VPLayer> getSystemLayers() {
        List<VPLayer> out = new ArrayList<>();
        for (VPLayer l : layers) if (l.isSystemLayer()) out.add(l);
        return out;
    }

    /** System layers first, then user layers, preserves current internal order. */
    public List<VPLayer> getRenderOrder() {
        List<VPLayer> out = new ArrayList<>();
        // system layers
        for (VPLayer l : layers) if (l.isSystemLayer()) out.add(l);
        // user layers
        for (VPLayer l : layers) if (!l.isSystemLayer()) out.add(l);
        return out;
    }

    public VPLayer getActiveLayer() { return activeLayer; }

    public void setActiveLayer(String name) {
        VPLayer old = activeLayer;
        for (VPLayer l : layers)
            if (l.getName().equalsIgnoreCase(name)) { activeLayer = l; break; }
        if (old instanceof DefaultVPLayer d) d.markThumbnailDirty();
        requestRepaint();
    }

    public void moveLayerUp(VPLayer l) {
        int i = idx(l);
        if (i > 0) { Collections.swap(layers, i, i - 1); requestRepaint(); }
    }

    public void moveLayerDown(VPLayer l) {
        int i = idx(l);
        if (i >= 0 && i < layers.size() - 1) { Collections.swap(layers, i, i + 1); requestRepaint(); }
    }

    /* === RENDER ALL (optional; most apps use SceneGraph instead) === */
    public void renderAll(SBGraphics2D g, Camera cam) {
        for (VPLayer l : layers) if (l.isVisible()) l.renderRaw(g, cam);
    }

    /* === THUMBNAIL / BG === */
    /** Old AWT path replacement. */
    public void setViewportBackgroundARGB(int argb) {
        viewportBgARGB = argb;
        for (VPLayer l : layers)
            if (l instanceof DefaultVPLayer d) d.setBackgroundARGB(argb);
        requestRepaint();
    }

    /** Kept for compatibility; remove after UI is updated. */
    @Deprecated
    public void setViewportBackground(java.awt.Color c) {
        if (c == null) return;
        int argb = (c.getAlpha() << 24) | (c.getRed() << 16) | (c.getGreen() << 8) | c.getBlue();
        setViewportBackgroundARGB(argb);
    }

    public void refreshAllThumbnails() {
        for (VPLayer l : layers)
            if (l instanceof DefaultVPLayer d) d.markThumbnailDirty();
    }

    public void requestRepaint() {
        // Hook for UI framework
    }
}
