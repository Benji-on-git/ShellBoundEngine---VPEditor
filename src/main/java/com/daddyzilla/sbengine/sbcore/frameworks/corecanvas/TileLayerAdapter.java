/**
 * ============================================================
 *  SBEngine – TileLayerAdapter
 * ============================================================
 *  Layer: Frameworks / CoreCanvas
 *
 *  Purpose
 *  -------
 *  Wraps a {@link CoreTileLayer} so it can be presented as a
 *  {@link CoreLayerContract} to the scene graph. Provides a
 *  layer-compatible view of the tile canvas without modifying
 *  the underlying {@link CoreTileLayer}.
 *
 *  What it does
 *  ------------
 *  • Adapts a {@link CoreTileLayer} to the {@link CoreLayerContract}
 *    interface, exposing identity, visibility, lock, opacity,
 *    rendering, thumbnail, duplication, and bounds methods.
 *
 *  • Delegates:
 *      - Rendering to {@link FrameworkUtils#renderTileSnapshot}.
 *      - Snapshot/bounds to {@link FrameworkUtils#getTileSnapshot},
 *        {@link FrameworkUtils#getTileSize}, and
 *        {@link FrameworkUtils#computeTileLayerBounds}.
 *      - Name cleaning and opacity clamping to {@link FrameworkUtils}.
 *
 *  • Does not alter the underlying tile layer. All changes are
 *    adapter-level only (name, visibility, lock, opacity).
 *
 *  Methods
 *  -------
 *  • {@link #renderRaw(SBGraphics2D, CoreCameraContract)} – renders a tile snapshot.  
 *  • {@link #generateThumbnailRaw(int)} – returns a minimal placeholder thumbnail.  
 *  • {@link #duplicate(String)} – tries to deep-clone the tile layer, falls back to shallow adapter.  
 *  • {@link #getX()}, {@link #getY()}, {@link #getWidth()}, {@link #getHeight()} – bounds derived from tiles.  
 *
 *  Usage
 *  -----
 *    CoreTileLayer tileLayer = ...;
 *    TileLayerAdapter adapter = new TileLayerAdapter(tileLayer);
 *    scene.addLayer(adapter);
 *
 *  When to use
 *  -----------
 *  Use this adapter whenever a tile-based canvas layer must be
 *  integrated into a scene graph or editor workflow that expects
 *  the {@link CoreLayerContract} interface.
 *
 *  Rationale
 *  ---------
 *  Decouples tile-layer internals from the scene graph contract,
 *  enabling consistent layer management and editor operations
 *  (visibility, duplication, thumbnails) without changing
 *  {@link CoreTileLayer} itself.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corecanvas;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Wraps a CoreTileLayer so it can be presented as a CoreLayerContract to the scene graph.
 * Rendering and bounds use FrameworkUtils helpers; no changes to CoreTileLayer are required.
 */
public final class TileLayerAdapter implements CoreLayerContract {

    private final CoreTileLayer tile;
    private String name = "Tiled Canvas";
    private boolean visible = true;
    private boolean locked = false;
    private float opacity = 1.0f; // UI-only; tile rendering here is opaque

    public TileLayerAdapter(CoreTileLayer tile) {
        if (tile == null) throw new IllegalArgumentException("tile == null");
        this.tile = tile;
    }

    // --- Identity ---
    @Override public String getName() { return name; }
    @Override public void setName(String name) { this.name = FrameworkUtils.cleanName(name, this.name); }
    @Override public String getTypeName() { return "Tiled Canvas (Adapter)"; }

    // --- Visibility / Lock / Opacity ---
    @Override public boolean isVisible() { return visible; }
    @Override public void setVisible(boolean visible) { this.visible = visible; }
    @Override public boolean isLocked() { return locked; }
    @Override public void setLocked(boolean locked) { this.locked = locked; }
    @Override public float getOpacity() { return opacity; }
    @Override public void setOpacity(float alpha) { this.opacity = FrameworkUtils.clampOpacity(alpha); }

    // --- System flag ---
    @Override public boolean isSystemLayer() { return false; }

    // --- Elements (none) ---
    @Override public List<CoreRenderable2D> getElements() { return Collections.emptyList(); }
    @Override public void addElement(CoreRenderable2D obj) { /* no-op */ }
    @Override public void removeElement(CoreRenderable2D obj) { /* no-op */ }
    @Override public void clearElements() { /* no-op */ }

    // --- Rendering ---
    @Override
    public void renderRaw(SBGraphics2D g, CoreCameraContract camera) {
        if (!visible || opacity <= 0f) return;

        // Snapshot + tile size via helpers, then render via helper.
        Map<CoreTileLayer.TileCoord, String> snap = FrameworkUtils.getTileSnapshot(tile);
        int tileSize = FrameworkUtils.getTileSize(tile);
        if (tileSize <= 0 || snap.isEmpty()) return;

        FrameworkUtils.renderTileSnapshot(g, camera, snap, tileSize);
    }

    // --- Thumbnail ---
    @Override public SBRawImage generateThumbnailRaw(int size) {
        // Minimal neutral thumb; you can later render a tiny snapshot if desired.
        return new SBRawImage(Math.max(1, size), Math.max(1, size));
    }
    @Override public boolean isThumbnailDirty() { return true; }
    @Override public void markThumbnailDirty() { /* no-op */ }
    @Override public void clearThumbnailDirty() { /* no-op */ }

    // --- Duplicate ---
    @Override
    public CoreLayerContract duplicate(String newName) {
        // Try to clone the underlying tile layer via CoreRenderable2D.clone()
        try {
            CoreRenderable2D cloned = tile.clone();
            if (cloned instanceof CoreTileLayer tlCopy) {
                TileLayerAdapter a = new TileLayerAdapter(tlCopy);
                a.name = FrameworkUtils.cleanName(newName, this.name + "_copy");
                a.visible = this.visible;
                a.locked = this.locked;
                a.opacity = this.opacity;
                return a;
            }
        } catch (Throwable ignore) { /* fallback below */ }

        // Fallback: shallow adapter pointing to same tile instance (not ideal, but safe)
        TileLayerAdapter a = new TileLayerAdapter(this.tile);
        a.name = FrameworkUtils.cleanName(newName, this.name + "_copy");
        a.visible = this.visible;
        a.locked = this.locked;
        a.opacity = this.opacity;
        return a;
    }

    // --- Bounds from tiles (best-effort) ---
    @Override public int getX() {
        IntRect2D b = boundsFromTiles(); return b.x;
    }
    @Override public int getY() {
        IntRect2D b = boundsFromTiles(); return b.y;
    }
    @Override public int getWidth()  {
        IntRect2D b = boundsFromTiles(); return b.width;
    }
    @Override public int getHeight() {
        IntRect2D b = boundsFromTiles(); return b.height;
    }

    private IntRect2D boundsFromTiles() {
        Map<CoreTileLayer.TileCoord, String> snap = FrameworkUtils.getTileSnapshot(tile);
        int ts = FrameworkUtils.getTileSize(tile);
        return FrameworkUtils.computeTileLayerBounds(snap, ts);
    }
}
