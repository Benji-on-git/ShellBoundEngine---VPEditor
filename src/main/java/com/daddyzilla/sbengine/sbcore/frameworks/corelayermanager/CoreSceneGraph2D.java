package com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.frameworks.coreutils.FrameworkUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Default 2D scene graph for SBEngine. Manages a list of CoreRenderable2D layers.
 * Each layer is rendered in order (bottom to top).
 * Implements CoreRenderable2D itself to be used as a layer or scene root.
 */
public class CoreSceneGraph2D implements CoreRenderable2D {

    private final List<CoreLayerContract> layers = new ArrayList<>();
    private final IntRect2D bounds = new IntRect2D(0, 0, 1, 1); // Optional: dynamic bounds

    // --- Rendering ---
    @Override
    public void render(SBGraphics2D g, CoreCameraContract camera) {
        for (CoreLayerContract layer : layers) {
            FrameworkUtils.renderLayer(layer, g, camera);
        }
    }

    @Override
    public IntRect2D getBounds() {
        return bounds;
    }

    @Override
    public CoreRenderable2D clone() {
        return FrameworkUtils.cloneSceneGraph(this);
    }

    // --- Layer Management ---

    public void addLayer(CoreLayerContract layer) {
        if (layer != null && !layers.contains(layer)) {
            layers.add(layer);
        }
    }

    public void removeLayer(CoreLayerContract layer) {
        layers.remove(layer);
    }

    public void setLayers(List<CoreLayerContract> newLayers) {
        FrameworkUtils.setSceneGraphLayers(this, newLayers);
    }

    public void clearLayers() {
        layers.clear();
    }

    public List<CoreLayerContract> getLayers() {
        return Collections.unmodifiableList(layers);
    }
}
