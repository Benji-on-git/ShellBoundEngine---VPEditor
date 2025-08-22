package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Layer and rendering helpers intended to replace FrameworkUtils usage.
 * Keep all layer management and render entry-points here so callers can import a single utility.
 */
public final class LayerRenderUtils {

    private LayerRenderUtils() {}

    /* ---------------------------------------------------------
     * Layer Rendering Utilities
     * --------------------------------------------------------- */

    /** Safe entry: render a layer only if it's visible. */
    public static void renderLayer(CoreLayerContract layer, SBGraphics2D g, CoreCameraContract camera) {
        if (layer == null || !layer.isVisible()) return;
        renderLayerRaw(layer, g, camera);
    }

    /** Direct render: skips visibility checks. */
    public static void renderLayerRaw(CoreLayerContract layer, SBGraphics2D g, CoreCameraContract camera) {
        if (layer != null) {
            layer.renderRaw(g, camera);
        }
    }

    /* ---------------------------------------------------------
     * Layer-Management helpers for CoreRenderable2D containers
     * --------------------------------------------------------- */

    /**
     * Try to add a layer to a CoreRenderable2D container.
     * Fast path for CoreSceneGraph2D, otherwise uses reflection to call addLayer(CoreLayerContract).
     */
    public static boolean addLayer(CoreRenderable2D container, CoreLayerContract layer) {
        if (container == null || layer == null) return false;

        if (container instanceof CoreSceneGraph2D g) {
            g.addLayer(layer);
            return true;
        }

        return tryInvoke(container, "addLayer",
                new Class<?>[]{CoreLayerContract.class},
                new Object[]{layer});
    }

    /**
     * Try to remove a layer from a CoreRenderable2D container.
     * Fast path for CoreSceneGraph2D, otherwise uses reflection to call removeLayer(CoreLayerContract).
     */
    public static boolean removeLayer(CoreRenderable2D container, CoreLayerContract layer) {
        if (container == null || layer == null) return false;

        if (container instanceof CoreSceneGraph2D g) {
            g.removeLayer(layer);
            return true;
        }

        return tryInvoke(container, "removeLayer",
                new Class<?>[]{CoreLayerContract.class},
                new Object[]{layer});
    }

    /**
     * Try to replace the container's layers list.
     * Fast path for CoreSceneGraph2D, otherwise tries common method names via reflection.
     */
    public static boolean setLayers(CoreRenderable2D container, List<CoreLayerContract> newLayers) {
        if (container == null) return false;

        if (container instanceof CoreSceneGraph2D g) {
            g.setLayers(newLayers);
            return true;
        }

        // Primary name
        if (tryInvoke(container, "setLayers",
                new Class<?>[]{List.class},
                new Object[]{newLayers})) {
            return true;
        }

        // Alternate names (be liberal)
        if (tryInvoke(container, "replaceLayers",
                new Class<?>[]{List.class},
                new Object[]{newLayers})) {
            return true;
        }

        if (tryInvoke(container, "setLayerOrder",
                new Class<?>[]{List.class},
                new Object[]{newLayers})) {
            return true;
        }

        return false;
    }

    /* ---------------------------------------------------------
     * Internal reflection helper
     * --------------------------------------------------------- */

    private static boolean tryInvoke(Object target, String methodName, Class<?>[] paramTypes, Object[] args) {
        try {
            Method m = target.getClass().getMethod(methodName, paramTypes);
            m.setAccessible(true);
            m.invoke(target, args);
            return true;
        } catch (ReflectiveOperationException ignore) {
            return false;
        }
    }
}
