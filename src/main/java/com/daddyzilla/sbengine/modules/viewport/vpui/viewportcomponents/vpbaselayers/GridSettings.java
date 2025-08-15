package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Shared grid state across all overlays/layers. */
public class GridSettings {
    public boolean enabled = true;
    public boolean showAxis = true;
    public int majorEvery = 8;
    public int gridSize = 32; // world units per cell

    // NEW (optional, defaults shown)
    public boolean antialias = false;           // AA off for crisp 1px lines
    public boolean drawMajor = false;            // draw every Nth major line
    public boolean skipGridOnAxes = true;       // avoid alpha-stacking at axes
    public float snapBias = 1e-4f;              // tiny bias before floor

    // grid and axis line color hook
    public SBGraphics2D.BlendMode blendModeGrid = SBGraphics2D.BlendMode.ALPHA;
    public SBGraphics2D.BlendMode blendModeAxes = SBGraphics2D.BlendMode.OVERWRITE;
    
    // Grid line Colours
    public int colorMinor = 0x11C8C8C8;         // Gridlines - minor ARGB
    public int colorMajor = 0x11A0A0A0;         // Gridlines - major ARGB

    // Axis line Colours 
    public int colorAxisX = 0x50FF0000;         // X axis ARGB - Horizontal
    public int colorAxisY = 0x503296FF;         // Y axis ARGB - Vertical
    public int colorOrigin = 0xFFFFFF00;        // Center dot ARGB

    // pixel thickness (device pixels)
    public int gridPixelThickness = 1;  // was hardcoded as 1px
    public int axisPixelThickness = 2;  // was AXIS_W = 2
    public int originDotSize = 9;       // center dot

    public GridSettings() {}
    public GridSettings(boolean enabled, boolean showAxis, int majorEvery, int gridSize) {
        this.enabled = enabled;
        this.showAxis = showAxis;
        this.majorEvery = majorEvery;
        this.gridSize = gridSize;
    }
}

