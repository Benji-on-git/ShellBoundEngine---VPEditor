package com.daddyzilla.sbengine.sbcore.frameworks.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Shared helper methods used across framework components (camera, layers, thumbnails, renderables).
 * This central utility class reduces duplication and allows easy global updates.
 */
public final class FrameworkUtils {

    private FrameworkUtils() {} // static only

    /* ---------------------------------------------------------
     * World-Screen Conversion Utilities
     * --------------------------------------------------------- */

    public static final class PointI {
        public final int x, y;
        public PointI(int x, int y) { this.x = x; this.y = y; }
    }

    public static final class PointF {
        public final float x, y;
        public PointF(float x, float y) { this.x = x; this.y = y; }
    }

    public static PointI worldToScreen(float worldX, float worldY, CoreCameraContract cam, int screenWidth, int screenHeight) {
        float sx = (worldX - cam.getX()) * cam.getZoom() + screenWidth * 0.5f;
        float sy = (worldY - cam.getY()) * cam.getZoom() + screenHeight * 0.5f;
        return new PointI(Math.round(sx), Math.round(sy));
    }

    public static PointF screenToWorld(int screenX, int screenY, CoreCameraContract cam, int screenWidth, int screenHeight) {
        float wx = (screenX - screenWidth * 0.5f) / cam.getZoom() + cam.getX();
        float wy = (screenY - screenHeight * 0.5f) / cam.getZoom() + cam.getY();
        return new PointF(wx, wy);
    }

    public static PointF screenToWorld(CoreCameraContract cam, int screenX, int screenY) {
        return screenToWorld(
                screenX, screenY,
                cam,
                (int) cam.getViewportWidth(),
                (int) cam.getViewportHeight()
        );
    }

    public static PointI getScreenOffsetForWorldPoint(CoreCameraContract cam, float dx, float dy) {
        int px = Math.round(dx * cam.getZoom());
        int py = Math.round(dy * cam.getZoom());
        return new PointI(px, py);
    }

    public static IntRect2D worldRectToScreenRect(IntRect2D worldRect, CoreCameraContract cam, int screenW, int screenH) {
        if (worldRect == null || worldRect.isEmpty()) return IntRect2D.empty();

        float z = cam.getZoom();
        int sx = Math.round((worldRect.x - cam.getX()) * z + screenW * 0.5f);
        int sy = Math.round((worldRect.y - cam.getY()) * z + screenH * 0.5f);
        int sw = Math.round(worldRect.width  * z);
        int sh = Math.round(worldRect.height * z);
        return IntRect2D.of(sx, sy, sw, sh);
    }

    public static PointF worldToScreenF(float worldX, float worldY, CoreCameraContract cam, int screenWidth, int screenHeight) {
        float sx = (worldX - cam.getX()) * cam.getZoom() + screenWidth  * 0.5f;
        float sy = (worldY - cam.getY()) * cam.getZoom() + screenHeight * 0.5f;
        return new PointF(sx, sy);
    }

    public static PointF worldToScreenF(float worldX, float worldY, CoreCameraContract cam) {
        return worldToScreenF(
                worldX, worldY, cam,
                (int) cam.getViewportWidth(),
                (int) cam.getViewportHeight()
        );
    }

    /* ---------------------------------------------------------
     * World-Space Utilities
     * --------------------------------------------------------- */

    public static IntRect2D computeBoundsFromRenderables(List<CoreRenderable2D> renderables) {
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;

        for (CoreRenderable2D r : renderables) {
            if (r == null) continue;
            try {
                float x = r.getX();
                float y = r.getY();
                int w = r.getWidth();
                int h = r.getHeight();
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x + w);
                maxY = Math.max(maxY, y + h);
            } catch (Throwable ignored) {}
        }

        if (minX < maxX && minY < maxY) {
            int x = (int) minX;
            int y = (int) minY;
            int w = (int) (maxX - minX);
            int h = (int) (maxY - minY);
            return IntRect2D.of(x, y, w, h);
        }

        return IntRect2D.empty();
    }

    public static float computeFramingZoom(int screenSize, float worldWidth, float worldHeight, float paddingFactor) {
        float zoomX = screenSize / (worldWidth + paddingFactor * 2f);
        float zoomY = screenSize / (worldHeight + paddingFactor * 2f);
        return Math.max(0.0001f, Math.min(zoomX, zoomY) * 0.98f);
    }

    public static float[] computeCenter(float left, float top, float width, float height) {
        float cx = left + width / 2f;
        float cy = top + height / 2f;
        return new float[]{cx, cy};
    }

    /* ---------------------------------------------------------
     * Camera Utilities
     * --------------------------------------------------------- */

    public static void clampZoom(CoreCameraContract cam, float minZoom, float maxZoom) {
        float z = cam.getZoom();
        if (z < minZoom) cam.setZoom(minZoom);
        if (z > maxZoom) cam.setZoom(maxZoom);
    }

    public static float safeZoom(float zoom, float minZoom, float maxZoom) {
        return Math.max(minZoom, Math.min(zoom, maxZoom));
    }

    public static void setCenteredViewport(CoreCameraContract cam, float centerX, float centerY, float zoom, float width, float height) {
        cam.setPosition(centerX, centerY);
        cam.setZoom(zoom);
        cam.setViewportSize(width, height);
    }

    /* ---------------------------------------------------------
     * Alpha/Opacity Utilities
     * --------------------------------------------------------- */

    public static float clampOpacity(float a) {
        return Math.max(0f, Math.min(1f, a));
    }

    /* ---------------------------------------------------------
     * Layer Naming Utilities
     * --------------------------------------------------------- */

    public static String cleanName(String name, String fallback) {
        if (name == null) return fallback;
        String trimmed = name.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    /* ---------------------------------------------------------
     * Color Utilities
     * --------------------------------------------------------- */

    public static boolean hasAlpha(int argb) {
        return (argb >>> 24) != 0;
    }

    /* ---------------------------------------------------------
     * Scene Graph Utilities
     * --------------------------------------------------------- */

    public static CoreSceneGraph2D cloneSceneGraph(CoreSceneGraph2D original) {
        CoreSceneGraph2D copy = new CoreSceneGraph2D();
        for (CoreLayerContract layer : original.getLayers()) {
            copy.addLayer(layer.duplicate(layer.getName() + "_copy"));
        }
        return copy;
    }

    public static List<CoreRenderable2D> getAllRenderables(CoreSceneGraph2D graph) {
        List<CoreRenderable2D> out = new ArrayList<>();
        for (CoreLayerContract layer : graph.getLayers()) {
            out.addAll(layer.getElements());
        }
        return out;
    }

    public static void setSceneGraphLayers(CoreSceneGraph2D graph, List<CoreLayerContract> newLayers) {
        graph.clearLayers();
        for (CoreLayerContract l : newLayers) {
            graph.addLayer(l);
        }
    }

    /* ---------------------------------------------------------
     * Tile Rendering Utilities
     * --------------------------------------------------------- */

    public static void renderTileSnapshot(
            SBGraphics2D g,
            CoreCameraContract cam,
            Map<CoreTileLayer.TileCoord, String> snapshot,
            int tileSize
    ) {
        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        if (screenW <= 0 || screenH <= 0) return;

        final float cx = cam.getX();
        final float cy = cam.getY();
        final float zoom = cam.getZoom();
        final float eps = 1e-4f;

        for (Map.Entry<CoreTileLayer.TileCoord, String> entry : snapshot.entrySet()) {
            final CoreTileLayer.TileCoord tilePos = entry.getKey();
            final String tileId = entry.getValue();

            float x0 = tilePos.x * tileSize;
            float y0 = tilePos.y * tileSize;
            float x1 = x0 + tileSize;
            float y1 = y0 + tileSize;

            int sx0 = (int) Math.floor((x0 - cx) * zoom + screenW * 0.5f + eps);
            int sy0 = (int) Math.floor((y0 - cy) * zoom + screenH * 0.5f + eps);
            int sx1 = (int) Math.floor((x1 - cx) * zoom + screenW * 0.5f + eps);
            int sy1 = (int) Math.floor((y1 - cy) * zoom + screenH * 0.5f + eps);

            int w = sx1 - sx0;
            int h = sy1 - sy0;
            if (w <= 0 || h <= 0) continue;
            if (sx1 <= 0 || sy1 <= 0 || sx0 >= screenW || sy0 >= screenH) continue;

            int color = "grass".equals(tileId) ? 0xFF50C878 : 0xFFD3D3D3;
            g.setColor(color).fillRect(sx0, sy0, w, h);
        }
    }

    public static IntRect2D computeTileLayerBounds(Map<CoreTileLayer.TileCoord, String> tiles, int tileSize) {
        if (tiles.isEmpty()) return new IntRect2D(0, 0, 0, 0);
        int minTX = Integer.MAX_VALUE, minTY = Integer.MAX_VALUE;
        int maxTX = Integer.MIN_VALUE, maxTY = Integer.MIN_VALUE;
        for (CoreTileLayer.TileCoord p : tiles.keySet()) {
            if (p.x < minTX) minTX = p.x;
            if (p.y < minTY) minTY = p.y;
            if (p.x > maxTX) maxTX = p.x;
            if (p.y > maxTY) maxTY = p.y;
        }
        int x = minTX * tileSize;
        int y = minTY * tileSize;
        int w = (maxTX - minTX + 1) * tileSize;
        int h = (maxTY - minTY + 1) * tileSize;
        return new IntRect2D(x, y, w, h);
    }

    /* ---------------------------------------------------------
     * Layer Rendering Utilities
     * --------------------------------------------------------- */

    /** Renders a layer if visible (safe entry point). */
    public static void renderLayer(CoreLayerContract layer, SBGraphics2D g, CoreCameraContract camera) {
        if (layer == null || !layer.isVisible()) return;
        renderLayerRaw(layer, g, camera);
    }

    /** Renders a layer directly, skipping visibility checks. */
    public static void renderLayerRaw(CoreLayerContract layer, SBGraphics2D g, CoreCameraContract camera) {
        if (layer != null) {
            layer.renderRaw(g, camera);
        }
    }

    /* ---------------------------------------------------------
     * Layer-Management Shims for CoreRenderable2D containers
     * --------------------------------------------------------- */

    /** Try to add a layer to a CoreRenderable2D container (e.g., CoreSceneGraph2D or any compatible host). */
    public static boolean addLayer(CoreRenderable2D container, CoreLayerContract layer) {
        if (container == null || layer == null) return false;

        // Fast path: known scene-graph type
        if (container instanceof CoreSceneGraph2D g) {
            g.addLayer(layer);
            return true;
        }

        // Reflection fallback: look for addLayer(CoreLayerContract)
        return tryInvoke(container, "addLayer",
                new Class<?>[]{CoreLayerContract.class},
                new Object[]{layer});
    }

    /** Try to remove a layer from a CoreRenderable2D container. */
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

    /** Try to replace the container's layer list. */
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

        // Alternate names (be liberal in what we accept)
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