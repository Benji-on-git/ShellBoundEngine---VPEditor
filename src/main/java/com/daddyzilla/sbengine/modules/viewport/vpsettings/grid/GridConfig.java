package com.daddyzilla.sbengine.modules.viewport.vpsettings.grid;

/** World/grid logic config that UI and renderers can share. */
public class GridConfig {
    /** Master toggle for grid visibility. */
    public boolean enabled = true;

    /** Draw world axes (X/Y) at origin. */
    public boolean showAxis = true;

    /** Every Nth line is a “major” line in world units. */
    public int majorEvery = 8;

    /** World units per grid cell (cell size). */
    public int gridSize = 32;

    /** Whether to draw major lines (if false, only minor lines). */
    public boolean drawMajor = false;

    /** Avoid stacking artifacts where axes overlap grid. */
    public boolean skipGridOnAxes = true;

    /** Tiny bias applied before floor for stable snapping. */
    public float snapBias = 1e-4f;

    public GridConfig() {}
    public GridConfig(boolean enabled, boolean showAxis, int majorEvery, int gridSize) {
        this.enabled = enabled;
        this.showAxis = showAxis;
        this.majorEvery = majorEvery;
        this.gridSize = gridSize;
    }
}
