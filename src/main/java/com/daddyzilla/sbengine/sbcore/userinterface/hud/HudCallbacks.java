package com.daddyzilla.sbengine.sbcore.userinterface.hud;

import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasMode;

public interface HudCallbacks {
    // Canvas mode toggle
    void onCanvasModeSelected(CanvasMode mode);

    // Feature toggles
    void onToggleGrid(boolean enabled);
    void onToggleAxes(boolean enabled);
    void onToggleSnap(boolean enabled);
    void onToggleGuides(boolean enabled);

    // Optional: viewport actions
    default void onZoomToFit() {}
}
