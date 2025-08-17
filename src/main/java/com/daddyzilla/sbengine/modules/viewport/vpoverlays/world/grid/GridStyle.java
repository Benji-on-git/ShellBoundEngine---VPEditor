package com.daddyzilla.sbengine.modules.viewport.vpoverlays.world.grid;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/** Rendering style for the grid (colors, pixel thickness, blend, AA). */
public class GridStyle {
    /** Use AA for lines; keep false for crisp 1px at 100% zoom. */
    public boolean antialias = false;

    /** Blend modes for grid vs axes. */
    public SBGraphics2D.BlendMode blendModeGrid = SBGraphics2D.BlendMode.ALPHA;
    public SBGraphics2D.BlendMode blendModeAxes = SBGraphics2D.BlendMode.OVERWRITE;

    /** Colors (ARGB). */
    public int colorMinor  = 0x11C8C8C8;  // minor gridlines
    public int colorMajor  = 0x11A0A0A0;  // major gridlines
    public int colorAxisX  = 0x50FF0000;  // X axis (horizontal)
    public int colorAxisY  = 0x503296FF;  // Y axis (vertical)
    public int colorOrigin = 0xFFFFFF00;  // origin dot

    /** Pixel thickness (device pixels). */
    public int gridPixelThickness  = 1;
    public int axisPixelThickness  = 2;
    public int originDotSize       = 9;
}
