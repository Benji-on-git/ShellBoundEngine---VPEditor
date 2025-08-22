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
