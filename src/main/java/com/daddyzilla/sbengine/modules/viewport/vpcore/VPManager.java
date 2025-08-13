package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.rig.Rig;
import com.daddyzilla.rig.RigCallbacks;
import com.daddyzilla.rig.RigWindow;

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
import com.daddyzilla.sbengine.modules.viewport.vpinput.InputManager;
import com.daddyzilla.sbengine.modules.viewport.vpinput.KeyboardInputHandler;
import com.daddyzilla.sbengine.modules.viewport.vpinput.MouseInputHandler;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPToolPanel; // HUD overlay
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;

import static com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*; // width(), height(), pixels()

/**
 * Headless/RIG-backed viewport manager. Builds camera, scene, base layers,
 * tools, HUD, and drives the native window + render loop.
 */
public class VPManager {

    private static final int VIEWPORT_BG_ARGB = 0xFF3C3C3C;
    private static final int BASE_GRID_SIZE   = 32;

    // RIG event type ints (must match RigWin.c)
    private static final int KEY_PRESS  = 0;
    private static final int KEY_RELEASE= 1;

    private static final int MOUSE_MOVE = 0;
    private static final int MOUSE_DOWN = 1;
    private static final int MOUSE_UP   = 2;
    private static final int MOUSE_WHEEL= 3;
    private static final int MOUSE_ENTER= 4;
    private static final int MOUSE_EXIT = 5;
    private static final int MOUSE_DRAG = 6;

    private final VPConfig config;
    private final VPState  state = new VPState();

    // Camera
    private final CameraManager     cameraManager;
    private final CameraController  controller;
    private final Camera            camera;

    // Input/tooling (headless)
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

    // HUD overlays (AWT-free)
    private final VPToolPanel toolHUD;

    // RIG window
    private RigWindow window;
    private long hwnd = 0L;
    private int winW, winH;
    private final boolean[] running = { true };

    public VPManager(VPConfig cfg) {
        this.config = cfg;

        // Shared camera
        this.cameraManager = new CameraManager(cfg.getWidth(), cfg.getHeight());
        this.camera        = cameraManager.getCamera();
        this.controller    = new CameraController(camera, input, cfg.getWidth(), cfg.getHeight());

        // Scene uses the shared camera
        this.scene = new SceneGraph(camera);

        // Grid settings
        gridSettings.gridSize  = BASE_GRID_SIZE;
        gridSettings.enabled   = true;
        gridSettings.showAxis  = true;

        // Base layers
        this.gridLayer   = new GridLayer("GridLayer", gridSettings, VIEWPORT_BG_ARGB);
        this.editorLayer = new EditorLayer("EditorLayer");

        layers.addLayer(gridLayer);   // bottom
        layers.addLayer(editorLayer); // top
        layers.setActiveLayer(editorLayer.getName());

        scene.addLayer(gridLayer);
        scene.addLayer(editorLayer);

        // Input manager (headless; no global AWT dispatcher)
        this.input.installGlobalDispatcher(); // no-op in headless impl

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
        sb.setDirtyRectanglesEnabled(false);   // start in full redraw
        sb.resize(cfg.getWidth(), cfg.getHeight());
        this.renderer = sb;

        // ===== HUD overlays =====
        this.toolHUD = new VPToolPanel(tools).at(12, 12).size(140, 28);
    }

    public void onViewportResized(int width, int height) {
        cameraManager.resize(width, height);
        controller.updateViewportSize(width, height);
        renderer.resize(width, height);
    }

    public void launch() {
        // Init renderer/tooling
        renderer.init(config);
        tools.register(placementTool);
        tools.activate("Placement");

        // Build window description
        RigWindow.Desc d = new RigWindow.Desc();
        d.title = "SBEngine Viewport";
        d.width = config.getWidth();
        d.height = config.getHeight();
        d.resizable = true;
        d.visible = true;

        // Create window & register callbacks
        window = new RigWindow(d, new RigCallbacks() {
            @Override
            public void onKey(int type, int keycode, int modifiers, long timeNanos) {
                // Update InputManager
                keyboardHandler.onKey(type, keycode, modifiers, timeNanos);

                // Forward to active tool via manager
                tools.onKey(keyboardHandler);

                // Quick-exit on ESC
                if (type == KEY_PRESS && keycode == 27) {
                    running[0] = false;
                }
            }

            @Override
            public void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos) {
                // Give HUD first shot (consumes if inside its bounds)
                if (toolHUD.onMouse(type, x, y, button, wheelDelta, modifiers, timeNanos)) return;

                // Route to viewport handler (pan/zoom) and tools
                mouseHandler.onMouse(type, x, y, button, wheelDelta, modifiers, timeNanos);

                switch (type) {
                    case MOUSE_DOWN -> tools.onMousePressed(mouseHandler);
                    case MOUSE_UP   -> tools.onMouseReleased(mouseHandler);
                    case MOUSE_MOVE -> tools.onMouseMoved(mouseHandler);
                    case MOUSE_DRAG -> tools.onMouseDragged(mouseHandler);
                    case MOUSE_WHEEL -> {
                        // mouseHandler already applied zoom; tools can react if needed
                        tools.onMouseMoved(mouseHandler);
                    }
                    default -> { /* ignore ENTER/EXIT for now */ }
                }
            }

            @Override
            public void onResize(int w, int h) {
                onViewportResized(w, h);
            }
        });

        hwnd = window.getHandle();
        winW = d.width;
        winH = d.height;

        long last = System.nanoTime();
        while (running[0]) {
            long now = System.nanoTime();
            float dt = (now - last) * 1e-9f;
            last = now;

            // Track size changes (also handled by callback)
            int ww = window.width();
            int hh = window.height();
            if (ww != winW || hh != winH) {
                winW = ww; winH = hh;
                onViewportResized(ww, hh);
            }

            // Update camera/tools
            input.pollInput();   // no-op placeholder
            controller.update(dt);

            // Render scene + HUD overlay
            renderer.render(state, toolHUD);
            SBRawImage frame = renderer.getFrame();
            if (frame != null) {
                Rig.present(
                    hwnd,
                    pixels(frame),
                    width(frame),
                    height(frame)
                );
            }

            // Pump Win32 messages
            Rig.poll();

            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }

        window.close();
    }

    /* ========= getters ========= */
    public CameraController  getCameraController()       { return controller; }
    public CameraManager     getCameraManager()          { return cameraManager; }
    public SceneGraph        getSceneGraph()             { return scene; }
    public VPLayerManager    getLayerManager()           { return layers; }
    public EditorToolManager getToolManager()            { return tools; }
    public Camera            getCamera()                 { return camera; }
    public SB2DCanvas        getRenderer()               { return renderer; }

    public GridSettings      getGridSettings()           { return gridSettings; }
    public GridLayer         getGridLayer()              { return gridLayer; }
    public EditorLayer       getEditorLayer()            { return editorLayer; }

    // Input hooks (kept for compatibility)
    public MouseInputHandler    getMouseInputHandler()    { return mouseHandler; }
    public KeyboardInputHandler getKeyboardInputHandler() { return keyboardHandler; }
    public InputManager         getKeyInput()             { return input; }

    public void setViewportBackground(int argb) {
        layers.setViewportBackgroundARGB(argb);
        gridLayer.setBackgroundARGB(argb);
        renderer.setBackgroundARGB(argb);
    }

    public void centerCameraOnOrigin() {
        cameraManager.centerOnOrigin();
    }
}
