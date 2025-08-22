package com.daddyzilla.sbengine.modules.viewport;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPConfig;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.sbcore.bootstrap.Initializers.CamShorthandInitializer;
import com.daddyzilla.sbengine.sbcore.bootstrap.Initializers.RenderingInitializer;
// SBAccess bootstrap pieces
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.productionlayerregistry.ProductionRegistry;

/**
 * Headless entry point for the SBEngine Viewport Editor.
 * No Swing/AWT. Let VPManager/RIG own the window & render loop.
 */
public final class ViewportEditor {
    private ViewportEditor() {}

    public static void main(String[] args) {
        // 0) SBAccess bootstrap (MUST happen before anything that calls SBAccess)
        //    If you have a real ProductionRegistry builder, use it here.
        //    For now, a minimal/no-op registry is fine (we’re not using NBT/JSON/Type yet).
        AccessManager.initialize(new ProductionRegistry(
            /* nbtFacadeManager   */ null,
            /* sbConfigManager    */ null,
            /* sbJsonFacadeMgr    */ null,
            /* sbTypeFacadeMgr    */ null,
            /* nbtFactory         */ null,
            /* sbConfigFactory    */ null,
            /* sbJsonFactory      */ null,
            /* sbTypeFactory      */ null,
            /* nbtCacheLogic      */ null,
            /* sbConfigCacheLogic */ null,
            /* sbJsonCacheLogic   */ null,
            /* sbTypeCacheLogic   */ null
        ));

        // 1) Register render/image/helpers + method-bus + aliases
        RenderingInitializer.init();

        // 2) Register your camera viewport shorthand aliases ("Cam", "CamResize", etc.)
        CamShorthandInitializer.init();

        // 3) Usual app setup
        VPConfig config = new VPConfig(1024, 768, false);

        // 4) Construct the editor/viewport manager (now safe—SBAccess is ready)
        VPManager manager = new VPManager(config);

        // Optional: initial camera setup
        manager.centerCameraOnOrigin();

        // 5) Hand off to the engine’s main loop
        manager.launch();
    }
}
