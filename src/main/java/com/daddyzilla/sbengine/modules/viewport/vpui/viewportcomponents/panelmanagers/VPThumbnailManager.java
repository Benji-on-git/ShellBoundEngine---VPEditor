package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.panelmanagers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.ThumbnailCamera;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayer;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;


import java.util.Objects;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * VPThumbnailManager (AWT-free)
 * - Renders a fixed-size square thumbnail (thumbPx x thumbPx)
 * - ALWAYS frames full content with a 5-grid padding on every side
 *   (padding measured in the layer's tile-size world units)
 */
public final class VPThumbnailManager {

    public interface Listener {
        void onThumbnailUpdated(CoreLayerContract layer, SBRawImage image);
    }

    @SuppressWarnings("unused")
    private final SB2DCanvas canvas;   // reserved for future use
    @SuppressWarnings("unused")
    private final CoreCameraContract thumbCamera; // API compat
    private final int thumbPx; // fixed output size

    private final Map<CoreLayerContract, SBRawImage> cache = new ConcurrentHashMap<>();
    private volatile Listener listener;

    private static final int DEFAULT_THUMB_BG = 0xFF3C3C3C;
    private static final int DEFAULT_TILE_SIZE_FALLBACK = 32;

    // Padding policy (grids on each side)
    private static final int PAD_GRIDS = 5;

    // Fallback window when no content exists (centered at origin)
    private static final int FALLBACK_WINDOW_GRIDS = 10;

    public VPThumbnailManager(SB2DCanvas canvas,
                              CoreCameraContract thumbCamera,
                              int thumbPx) {
        this.canvas = Objects.requireNonNull(canvas, "canvas");
        this.thumbCamera = Objects.requireNonNull(thumbCamera, "thumbCamera");
        if (thumbPx <= 0) throw new IllegalArgumentException("thumbPx must be > 0");
        this.thumbPx = thumbPx;
    }

    public void setListener(Listener listener) { this.listener = listener; }

    public void request(CoreLayerContract layer) {
        if (layer == null || layer.isSystemLayer()) return;
        if (!layer.isThumbnailDirty()) return;
        refreshNow(layer);
    }

    public void refreshNow(CoreLayerContract layer) {
        if (layer == null || layer.isSystemLayer()) return;

        SBRawImage img = render(layer);
        cache.put(layer, img);
        layer.clearThumbnailDirty();
        Listener l = this.listener;
        if (l != null) l.onThumbnailUpdated(layer, img);
    }

    public void refreshAll(Iterable<CoreLayerContract> layers) {
        if (layers == null) return;
        for (CoreLayerContract l : layers) refreshNow(l);
    }

    public SBRawImage getCached(CoreLayerContract layer) { return cache.get(layer); }

    public void drop(CoreLayerContract layer) { cache.remove(layer); }

    /** Render a fixed-size thumbnail; camera frames full content + 5-grid padding. */
    private SBRawImage render(CoreLayerContract layer) {
        final int s = thumbPx;

        int bg = DEFAULT_THUMB_BG;
        if (layer instanceof CoreLayer dvl) {
            int argb = dvl.getBackgroundARGB();
            if (((argb >>> 24) & 0xFF) != 0) bg = argb;
        }

        SBRawImage img = new SBRawImage(s, s, bg);
        SBGraphics2D g = img.createGraphics();

        ThumbnailCamera cam = new ThumbnailCamera();
        cam.setViewportSize(s, s);

        WorldBounds wb = computeWorldBounds(layer);
        if (wb.valid()) {
            final int tileSize = (wb.tileSize > 0) ? wb.tileSize : DEFAULT_TILE_SIZE_FALLBACK;

            // --- ALWAYS add 5-grid padding on all sides ---
            final float pad = PAD_GRIDS * (float) tileSize;

            final float worldL = wb.minX - pad;
            final float worldT = wb.minY - pad;
            final float worldW = (wb.maxX - wb.minX) + 2f * pad;
            final float worldH = (wb.maxY - wb.minY) + 2f * pad;

            final int rx = (int) Math.floor(worldL);
            final int ry = (int) Math.floor(worldT);
            final int rw = (int) Math.ceil(worldW);
            final int rh = (int) Math.ceil(worldH);

            cam.frameBounds(new IntRect2D(rx, ry, rw, rh), 0f); // already padded
        } else {
            // No content: show a 10x10 grids window centered at origin
            final int tileSize = DEFAULT_TILE_SIZE_FALLBACK;
            final float sideWorld = FALLBACK_WINDOW_GRIDS * (float) tileSize;
            final int x = (int) Math.floor(-sideWorld * 0.5f);
            final int y = (int) Math.floor(-sideWorld * 0.5f);
            final int w = (int) Math.ceil(sideWorld);
            final int h = (int) Math.ceil(sideWorld);
            cam.frameBounds(new IntRect2D(x, y, w, h), 0f);
        }

        layer.renderRaw(g, cam);
        return img;
    }

    /** Internal float bounds + inferred tileSize for padding. */
    private static final class WorldBounds {
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        int tileSize = -1;
        void include(float x, float y, float w, float h) {
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x + w);
            maxY = Math.max(maxY, y + h);
        }
        boolean valid() { return minX < maxX && minY < maxY; }
    }

    /** Union of tile bounds (pixel-world) and renderable bounds. */
    private WorldBounds computeWorldBounds(CoreLayerContract layer) {
        WorldBounds b = new WorldBounds();

        if (layer instanceof CoreLayer dvl) {
            CoreTileLayer tl = dvl.getTileLayer();
            if (tl != null) {
                IntRect2D tb = tl.getBounds(); // already pixel-world
                if (tb != null && tb.width > 0 && tb.height > 0) {
                    b.include(tb.x, tb.y, tb.width, tb.height);
                }
                b.tileSize = Math.max(b.tileSize, tl.getTileSize());
            }
        }

        try {
            for (var r : layer.getElements()) {
                if (r == null) continue;
                try {
                    float x = (float) r.getX();
                    float y = (float) r.getY();
                    int   w = r.getWidth();
                    int   h = r.getHeight();
                    if (w > 0 && h > 0) b.include(x, y, w, h);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}

        return b;
    }
}
