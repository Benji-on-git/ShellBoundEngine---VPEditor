package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.sbengine.modules.viewport.vpinput.InputManager;
import com.daddyzilla.sbengine.modules.viewport.vpinput.KeyboardInputHandler;
import com.daddyzilla.sbengine.modules.viewport.vpinput.MouseInputHandler;
import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraController;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraManager;
import com.daddyzilla.sbengine.modules.viewport.vpoverlays.GridSettings;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers.GridLayer;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers.EditorLayer;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.SceneGraph;
import com.daddyzilla.sbengine.modules.viewport.vptools.PlacementTool;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;

public class VPManager {

    private static final int VIEWPORT_BG_ARGB = 0xFF3C3C3C;
    private static final int BASE_GRID_SIZE   = 32;

    private final VPConfig config;
    private final VPState  state = new VPState();

    // Camera
    private final CameraManager     cameraManager;
    private final CameraController  controller;
    private final Camera            camera;

    // Input/tooling
    private final InputManager          input  = new InputManager();
    private final EditorToolManager     tools  = new EditorToolManager();
    private final MouseInputHandler     mouseHandler;
    private final KeyboardInputHandler  keyboardHandler;

    // Scene / layers / renderer
    private final VPLayerManager layers = new VPLayerManager();
    private final SceneGraph     scene;
    private final SB2DCanvas     renderer;

    // Base layers + shared grid state
    private final GridSettings gridSettings = new GridSettings();
    private final GridLayer    gridLayer;
    private final EditorLayer  editorLayer;

    // Tools
    private final PlacementTool placementTool;

    public VPManager(VPConfig cfg) {
        this.config = cfg;

        // Shared camera
        this.cameraManager = new CameraManager(cfg.getWidth(), cfg.getHeight());
        this.camera        = cameraManager.getCamera();
        this.controller    = new CameraController(camera, input, cfg.getWidth(), cfg.getHeight());

        // Scene uses the shared camera
        this.scene = new SceneGraph(camera);

        // Grid settings (shared across any grid overlays you add later)
        gridSettings.gridSize  = BASE_GRID_SIZE;
        gridSettings.enabled   = true;
        gridSettings.showAxis  = true;

        // Base layers
        this.gridLayer   = new GridLayer("GridLayer", gridSettings, VIEWPORT_BG_ARGB);
        this.editorLayer = new EditorLayer("EditorLayer");

        layers.addLayer(gridLayer);                 // bottom
        layers.addLayer(editorLayer);               // top
        layers.setActiveLayer(editorLayer.getName());

        scene.addLayer(gridLayer);
        scene.addLayer(editorLayer);

        // Tool manager
        this.input.installGlobalDispatcher();

        // Tools
        this.placementTool  = new PlacementTool(BASE_GRID_SIZE, layers, camera, tools, this::getRenderer);
        this.mouseHandler    = new MouseInputHandler(tools, controller);
        this.keyboardHandler = new KeyboardInputHandler(input);

        // Renderer orchestrator (AWT-free)
        SB2DCanvas sb = new SB2DCanvas();
        sb.setBackgroundARGB(VIEWPORT_BG_ARGB);
        sb.setCamera(camera);
        sb.setSceneGraph(scene);
        sb.setToolManager(tools);
        sb.setDirtyRectanglesEnabled(false);   // start in full redraw; you can toggle later
        sb.resize(cfg.getWidth(), cfg.getHeight());
        this.renderer = sb;
    }

    public void onViewportResized(int width, int height) {
        cameraManager.resize(width, height);
        controller.updateViewportSize(width, height);   // if your controller needs it
        renderer.resize(width, height);
    }

    public void launch() {
        renderer.init(config);
        tools.register(placementTool);
        tools.activate("Placement");

        long last = System.nanoTime();
        while (true) {
            long now = System.nanoTime();
            float dt = (now - last) / 1_000_000_000f;
            last = now;

            state.setTimeElapsed(state.getTimeElapsed() + dt);
            input.pollInput();
            controller.update(dt);

            // No explicit overlays here — grid is in gridLayer now
            renderer.render(state);

            try { Thread.sleep(16); } catch (InterruptedException ignored) {}
        }
    }

    /* ========= getters ========= */
    public CameraController getCameraController()       { return controller; }
    public CameraManager    getCameraManager()          { return cameraManager; }
    public SceneGraph       getSceneGraph()             { return scene; }
    public VPLayerManager   getLayerManager()           { return layers; }
    public EditorToolManager getToolManager()           { return tools; }
    public Camera           getCamera()                 { return camera; }
    public SB2DCanvas       getRenderer()               { return renderer; }

    public GridSettings     getGridSettings()           { return gridSettings; }
    public GridLayer        getGridLayer()              { return gridLayer; }
    public EditorLayer      getEditorLayer()            { return editorLayer; }

    // Input hooks for Swing wrappers
    public MouseInputHandler    getMouseInputHandler()    { return mouseHandler; }
    public KeyboardInputHandler getKeyboardInputHandler() { return keyboardHandler; }
    public InputManager         getKeyInput()             { return input; }

    public void setViewportBackground(int argb) {
        layers.setViewportBackgroundARGB(argb);   // if your manager propagates this
        gridLayer.setBackgroundARGB(argb);        // ensure base shows the new bg immediately
        renderer.setBackgroundARGB(argb);         // keep canvas consistent
    }

    public void centerCameraOnOrigin() {
        cameraManager.centerOnOrigin();
    }
}
