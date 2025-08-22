/**
 * ============================================================
 *  SBEngine – CanvasHost
 * ============================================================
 *  Layer: Frameworks / CoreCanvas
 *
 *  Purpose
 *  -------
 *  Owns and manages the two core canvas layer implementations:
 *  a {@link CoreTileLayer} and a {@link CoreFreeDrawLayer}.
 *  Provides a unified view of the currently active layer via
 *  {@link CoreLayerContract}, allowing the scene graph and
 *  tools to remain mode-agnostic.
 *
 *  What it does
 *  ------------
 *  • Wraps:
 *      - Raw {@link CoreTileLayer} (tile-specific operations).
 *      - Adapter {@link CoreLayerContract} view of the tile layer.
 *      - {@link CoreFreeDrawLayer} for freeform drawing.
 *
 *  • Maintains an active {@link CanvasMode} (default=TILED).
 *
 *  • Exposes:
 *      - {@link #getActiveLayer()} → current active layer as a
 *        {@link CoreLayerContract}.
 *      - {@link #getTileLayer()} / {@link #getFreeLayer()} →
 *        direct access to underlying implementations.
 *      - {@link #getMode()} / {@link #setMode(CanvasMode)} →
 *        manage current canvas mode.
 *
 *  • Provides convenience helpers (via {@link FrameworkUtils}):
 *      - {@link #isTileCanvasEmpty()} – test if tile layer has no tiles.
 *      - {@link #getTileCanvasSize()} – safe lookup of tile size.
 *      - {@link #clearTileCanvas()}   – clear tile layer safely.
 *
 *  Usage
 *  -----
 *    CanvasHost host = new CanvasHost(tileLayer, freeLayer);
 *    CoreLayerContract active = host.getActiveLayer();
 *    if (host.getMode() == CanvasMode.TILED) {
 *        // tile-specific logic
 *    }
 *
 *  When to use
 *  -----------
 *  Use this class whenever an editor or runtime system needs
 *  to work with a canvas that can switch between tiled and
 *  free-draw modes while exposing a consistent contract to
 *  the scene graph and tools.
 *
 *  Rationale
 *  ---------
 *  Centralizes ownership of both canvas types, keeping switching
 *  logic clean and ensuring all external systems only see a
 *  consistent {@link CoreLayerContract} interface. This reduces
 *  duplication and isolates mode-specific logic to one place.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corecanvas;

import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreFreeDrawLayer;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;

public final class CanvasHost {
    private final CoreTileLayer tileLayerRaw;              // original tile layer (for tile-specific ops)
    private final CoreLayerContract tileLayerAsContract;   // adapter -> always CoreLayerContract
    private final CoreFreeDrawLayer freeLayer;

    private CanvasMode mode = CanvasMode.TILED;

    public CanvasHost(CoreTileLayer tileLayer, CoreFreeDrawLayer freeLayer) {
        if (tileLayer == null) throw new IllegalArgumentException("tileLayer == null");
        if (freeLayer == null) throw new IllegalArgumentException("freeLayer == null");
        this.tileLayerRaw = tileLayer;
        this.tileLayerAsContract = new TileLayerAdapter(tileLayer); // <— adapter fixes type mismatch
        this.freeLayer = freeLayer;
    }

    public CanvasMode getMode() { return mode; }
    public void setMode(CanvasMode mode) { this.mode = (mode != null ? mode : CanvasMode.TILED); }

    /** The single layer that should be presented to the scene/tools right now (always CoreLayerContract). */
    public CoreLayerContract getActiveLayer() {
        return (mode == CanvasMode.FREEDRAW) ? freeLayer : tileLayerAsContract;
    }

    // Access to the underlying implementations if needed
    public CoreTileLayer getTileLayer() { return tileLayerRaw; }
    public CoreFreeDrawLayer getFreeLayer() { return freeLayer; }

    /* -------- Convenience helpers that delegate to FrameworkUtils -------- */

    /** True if the tile canvas currently has no tiles. */
    public boolean isTileCanvasEmpty() {
        return FrameworkUtils.isTileLayerEmpty(tileLayerRaw);
    }

    /** Safe tile size lookup via helper (0 if unavailable). */
    public int getTileCanvasSize() {
        return FrameworkUtils.getTileSize(tileLayerRaw);
    }

    /** Clear all tiles using helper (prefers CoreTileLayer.clear(), falls back to removeTile loop). */
    public void clearTileCanvas() {
        FrameworkUtils.clearTileLayer(tileLayerRaw);
    }
}
