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
