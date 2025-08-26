package com.daddyzilla.sbengine.modules.viewport;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPConfig;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.sbcore.bootstrap.Initializers.CamShorthandInitializer;
import com.daddyzilla.sbengine.sbcore.bootstrap.Initializers.RenderingInitializer;
// SBAccess bootstrap pieces
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.productionlayerregistry.ProductionRegistry;

public final class ViewportEditor {
    private ViewportEditor() {}

    public static void main(String[] args) {
        // 0) AccessManager singleton + production registry
        AccessManager.init();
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

        // 1) Render/image/helpers + method-bus + aliases
        RenderingInitializer.init();

        // 2) Camera shorthand aliases (“Cam*” helpers)
        CamShorthandInitializer.init();

        // 3) App config (logical size)
        VPConfig config = new VPConfig(1024, 768, false);

        // 4) Start the GPU bridge window now.  - Test GPU Window
        //    - Title appears on the GLFW window
        //    - F10 toggles GPU <-> CPU fallback (handled internally)
        //    - Pass null for InputManager for now (we can wire later)
       // RenderingInitializer.initGPUBridge(
        //        1024, 768,
        //        "Viewport Editor (GPU)",
        //        null /* InputManager facade if you’ve registered one */
       // );

        // Optional: start in CPU mode instead of GPU
        // RenderingInitializer.useGPU(false);

        // 5) Build viewport manager
        VPManager manager = new VPManager(config);
        manager.centerCameraOnOrigin();

        // 6) Hand off to your main loop
        try {
            manager.launch();
        } finally {
            // Ensure the GLFW window and GPU backend are released
           // RenderingInitializer.shutdownGPUBridge(); - just commented this out to stop the second gpu test window.
        }
    }
}
