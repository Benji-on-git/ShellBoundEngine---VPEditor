package com.daddyzilla.sbengine.modules.viewport;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPConfig;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;

/**
 * Headless entry point for the SBEngine Viewport Editor.
 * No Swing/AWT. Let VPManager/RIG own the window & render loop.
 */
public final class ViewPortEditor {
    private ViewPortEditor() {}

    public static void main(String[] args) {
        // Engine config: width, height, vsync (or whatever your VPConfig ctor expects)
        VPConfig config = new VPConfig(1024, 768, false);

        // Construct the editor/viewport manager
        VPManager manager = new VPManager(config);

        // Optional: initial camera setup
        manager.centerCameraOnOrigin();

        // Hand off to the engine’s main loop (RIG-backed windowing/rendering)
        // This should block until the app exits.
        manager.launch();
    }
}
