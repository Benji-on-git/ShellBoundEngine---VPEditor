package com.daddyzilla.sbengine.sbcore.frameworks.corelayers;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A simple sparse grid of tile-ids (AWT-free).
 * Thread-safe (internal lock). Exposes getTileSize() + getBounds() helpers.
 */
public class CoreTileLayer implements CoreRenderable2D {

    /** Immutable integer point used as a map key (AWT-free). */
    public static final class TileCoord {
        public final int x, y;
        public TileCoord(int x, int y) { this.x = x; this.y = y; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TileCoord)) return false;
            TileCoord that = (TileCoord) o;
            return x == that.x && y == that.y;
        }
        @Override public int hashCode() { return (x * 73856093) ^ (y * 19349663); }
        @Override public String toString() { return "TileCoord{" + x + "," + y + "}"; }
    }

    private final Map<TileCoord, String> tiles = new HashMap<>();
    private final int tileSize;
    private final Object tileLock = new Object();

    public CoreTileLayer(int tileSize) {
        this.tileSize = tileSize;
    }

    public int getTileSize() { return tileSize; }

    @Override
    public IntRect2D getBounds() {
        synchronized (tileLock) {
            if (tiles.isEmpty()) return new IntRect2D(0, 0, 0, 0);
            int minTX = Integer.MAX_VALUE, minTY = Integer.MAX_VALUE;
            int maxTX = Integer.MIN_VALUE, maxTY = Integer.MIN_VALUE;
            for (TileCoord p : tiles.keySet()) {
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
    }

    public void setTile(int x, int y, String tileId) {
        Objects.requireNonNull(tileId, "tileId");
        synchronized (tileLock) {
            tiles.put(new TileCoord(x, y), tileId);
        }
    }

    public void removeTile(int x, int y) {
        synchronized (tileLock) {
            tiles.remove(new TileCoord(x, y));
        }
    }

    public String getTile(int x, int y) {
        synchronized (tileLock) {
            return tiles.get(new TileCoord(x, y));
        }
    }

    public Map<TileCoord, String> getAllTiles() {
        synchronized (tileLock) {
            return new HashMap<>(tiles);
        }
    }

    @Override
    public void render(SBGraphics2D g, CoreCameraContract cam) {
        final Map<TileCoord, String> snapshot;
        synchronized (tileLock) {
            snapshot = new HashMap<>(tiles);
        }

        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        if (screenW <= 0 || screenH <= 0) return;

        final float cx   = cam.getX();
        final float cy   = cam.getY();
        final float zoom = cam.getZoom();
        final float eps  = 1e-4f;

        for (Map.Entry<TileCoord, String> entry : snapshot.entrySet()) {
            final TileCoord tilePos = entry.getKey();
            final String tileId     = entry.getValue();

            final float x0 = tilePos.x * (float) tileSize;
            final float y0 = tilePos.y * (float) tileSize;
            final float x1 = x0 + tileSize;
            final float y1 = y0 + tileSize;

            final int sx0 = (int) Math.floor((x0 - cx) * zoom + screenW * 0.5f + eps);
            final int sy0 = (int) Math.floor((y0 - cy) * zoom + screenH * 0.5f + eps);
            final int sx1 = (int) Math.floor((x1 - cx) * zoom + screenW * 0.5f + eps);
            final int sy1 = (int) Math.floor((y1 - cy) * zoom + screenH * 0.5f + eps);

            final int w = sx1 - sx0;
            final int h = sy1 - sy0;
            if (w <= 0 || h <= 0) continue;
            if (sx1 <= 0 || sy1 <= 0 || sx0 >= screenW || sy0 >= screenH) continue;

            final int color = "grass".equals(tileId) ? 0xFF50C878 : 0xFFD3D3D3;
            g.setColor(color).fillRect(sx0, sy0, w, h);
        }
    }

    @Override
    public CoreRenderable2D clone() {
        CoreTileLayer copy = new CoreTileLayer(tileSize);
        synchronized (tileLock) {
            for (Map.Entry<TileCoord, String> e : tiles.entrySet()) {
                copy.setTile(e.getKey().x, e.getKey().y, e.getValue());
            }
        }
        return copy;
    }
}
