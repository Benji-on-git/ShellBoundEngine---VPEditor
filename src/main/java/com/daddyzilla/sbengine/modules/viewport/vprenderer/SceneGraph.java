package com.daddyzilla.sbengine.modules.viewport.vprenderer;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayer;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SceneGraph controls layered rendering by drawing VPLayers
 * in the correct order, applying camera transformation to each.
 */
public class SceneGraph {

    private final List<VPLayer> layers = new ArrayList<>();
    private Camera camera;

    public SceneGraph(Camera camera) {
        this.camera = camera;
    }

    /** Renders all visible layers using the internal camera. */
    public void render(SBGraphics2D g) {
        if (camera == null) return;
        render(g, camera);
    }

    /** Renders all visible layers using a provided camera (override). */
    public void render(SBGraphics2D g, Camera cam) {
        if (cam == null) return;
        for (VPLayer layer : layers) {
            if (layer.isVisible()) {
                // Use engine-native path; VPLayer has a default fallback if not overridden.
                layer.renderRaw(g, cam);

                // TEMP: faint top strip so we know we're in SceneGraph
                g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE);
                g.setColor(0xFF101010);
                g.fillRect(0, 0, g.width(), 2);
            }
        }
    }


    public void addLayer(VPLayer layer) {
        if (layer != null && !layers.contains(layer)) layers.add(layer);
    }

    public void removeLayer(VPLayer layer) { layers.remove(layer); }

    public void clear() { layers.clear(); }

    public List<VPLayer> getAllLayers() { return Collections.unmodifiableList(layers); }

    public void setLayers(List<VPLayer> newLayers) {
        layers.clear();
        if (newLayers != null) layers.addAll(newLayers);
    }

    public void reorderLayers(List<VPLayer> newOrder) {
        if (newOrder != null && newOrder.size() == layers.size()) {
            layers.clear();
            layers.addAll(newOrder);
        }
    }

    public void setCamera(Camera camera) { this.camera = camera; }
    public Camera getCamera() { return camera; }
}
