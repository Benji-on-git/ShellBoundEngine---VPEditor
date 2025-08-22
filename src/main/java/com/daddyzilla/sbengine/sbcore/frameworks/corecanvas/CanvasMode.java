/**
 * ============================================================
 *  SBEngine – CanvasMode
 * ============================================================
 *  Layer: Frameworks / CoreCanvas
 *
 *  Purpose
 *  -------
 *  Defines the two operating modes of a canvas: tiled editing
 *  (grid-aligned tiles) and free-draw editing (pixel or stroke-based).
 *  Used by {@link CanvasHost} and {@link CanvasController} to
 *  determine which layer and toolset should be active.
 *
 *  Enum Values
 *  -----------
 *  • {@link #TILED}  
 *    Grid-based canvas mode. Active layer is a {@code CoreTileLayer},
 *    tools are oriented around placement/removal of tiles.
 *
 *  • {@link #FREEDRAW}  
 *    Freeform canvas mode. Active layer is a {@code CoreFreeDrawLayer},
 *    tools are oriented around brush strokes and raw drawing.
 *
 *  Methods
 *  -------
 *  • {@link #uiLabel()}  
 *    Returns a human-readable string for UI contexts:
 *      - {@code TILED}   → "Canvas: Tiled"
 *      - {@code FREEDRAW} → "Canvas: Free Draw"
 *
 *  Usage
 *  -----
 *    CanvasMode mode = CanvasMode.TILED;
 *    String label = mode.uiLabel(); // → "Canvas: Tiled"
 *
 *  Rationale
 *  ---------
 *  Provides a type-safe, centralized definition of canvas modes,
 *  ensuring consistency across host, controller, tools, and UI.
 *  Prevents reliance on magic strings or ad-hoc mode checks.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corecanvas;

public enum CanvasMode {
    TILED, FREEDRAW;

    public String uiLabel() {
        return switch (this) {
            case TILED -> "Canvas: Tiled";
            case FREEDRAW -> "Canvas: Free Draw";
        };
    }
}
