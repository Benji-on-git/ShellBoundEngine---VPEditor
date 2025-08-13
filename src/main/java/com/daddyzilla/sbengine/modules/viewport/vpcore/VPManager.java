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

// HUD overlay
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPToolPanel;

// ✅ NEW cross-platform input (sbcore)
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanager;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;

import static com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*; // width(), height(), pixels()

/**
 * Headless/RIG-backed viewport manager.
 *
 * This version uses ONLY the sbcore inputmanager (no legacy vpinput).
 * Any downstream classes still referencing old handlers will fail to compile,
 * making it obvious what needs to be migrated.
 */
public class VPManager {

    private static final int VIEWPORT_BG_ARGB = 0xFF3C3C3C;
    private static final int BASE_GRID_SIZE   = 32;

    // RIG event type ints (must match RigWin.c)
    private static final int KEY_PRESS   = 0;
    private static final int KEY_RELEASE = 1;

    private static final int MOUSE_MOVE  = 0;
    private static final int MOUSE_DOWN  = 1;
    private static final int MOUSE_UP    = 2;
    private static final int MOUSE_WHEEL = 3;
    private static final int MOUSE_ENTER = 4;
    private static final int MOUSE_EXIT  = 5;
    private static final int MOUSE_DRAG  = 6;

    private final VPConfig config;
    private final VPState  state = new VPState();

    // Camera
    private final CameraManager    cameraManager;
    private final Camera           camera;

    // ✅ New input façade (strict)
    private final inputmanager coreInput = new inputmanager();

    // Controller now expected to use sbcore inputmanager
    private final CameraController controller;

    // Scene / layers / renderer
    private final VPLayerManager layers = new VPLayerManager();
    private final SceneGraph     scene;
    private final SB2DCanvas     renderer;

    // Base layers + shared grid state
    private final GridSettings gridSettings = new GridSettings();
    private final GridLayer    gridLayer;
    private final EditorLayer  editorLayer;

    // Tools (will likely need migration to read from inputmanager)
    private final EditorToolManager tools = new EditorToolManager();
    private final PlacementTool     placementTool;

    // HUD overlays (AWT-free)
    private final VPToolPanel toolHUD;

    // RIG window
    private RigWindow window;
    private long hwnd = 0L;
    private int winW, winH;
    private final boolean[] running = { true };

    // Track absolute & relative mouse for core input
    private int lastMouseX = 0, lastMouseY = 0;
    private boolean haveLastMouse = false;

    public VPManager(VPConfig cfg) {
        this.config = cfg;

        // Shared camera
        this.cameraManager = new CameraManager(cfg.getWidth(), cfg.getHeight());
        this.camera        = cameraManager.getCamera();

        // 🚨 BREAKING CHANGE: CameraController should accept sbcore inputmanager now
        this.controller    = new CameraController(camera, coreInput, cfg.getWidth(), cfg.getHeight());

        // Scene uses the shared camera
        this.scene = new SceneGraph(camera);

        // Grid settings
        gridSettings.gridSize = BASE_GRID_SIZE;
        gridSettings.enabled  = true;
        gridSettings.showAxis = true;

        // Base layers
        this.gridLayer   = new GridLayer("GridLayer", gridSettings, VIEWPORT_BG_ARGB);
        this.editorLayer = new EditorLayer("EditorLayer");

        layers.addLayer(gridLayer);   // bottom
        layers.addLayer(editorLayer); // top
        layers.setActiveLayer(editorLayer.getName());

        scene.addLayer(gridLayer);
        scene.addLayer(editorLayer);

        // Tools (PlacementTool likely needs migration later to query input via coreInput)
        this.placementTool = new PlacementTool(BASE_GRID_SIZE, layers, camera, tools, this::getRenderer);

        // Renderer orchestrator (AWT-free)
        SB2DCanvas sb = new SB2DCanvas();
        sb.setBackgroundARGB(VIEWPORT_BG_ARGB);
        sb.setCamera(camera);
        sb.setSceneGraph(scene);
        sb.setToolManager(tools);
        sb.setDirtyRectanglesEnabled(false);   // start in full redraw
        sb.resize(cfg.getWidth(), cfg.getHeight());
        this.renderer = sb;

        // HUD overlays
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

        // Build window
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
                // Normalize to sbcore inputmanager events
                switch (type) {
                    case KEY_PRESS -> coreInput.pushEvent(inputmanager.keyDown(mapKeycode(keycode, modifiers)));
                    case KEY_RELEASE -> coreInput.pushEvent(inputmanager.keyUp(mapKeycode(keycode, modifiers)));
                }

                // Quick-exit on ESC (using raw keycode for now)
                if (type == KEY_PRESS && keycode == 27) {
                    running[0] = false;
                }
            }

            @Override
            public void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos) {
                // Give HUD first shot; if it consumes, we still feed core mouse pos for consistency
                boolean hudConsumed = toolHUD.onMouse(type, x, y, button, wheelDelta, modifiers, timeNanos);

                // Compute deltas
                int dx = haveLastMouse ? (x - lastMouseX) : 0;
                int dy = haveLastMouse ? (y - lastMouseY) : 0;
                lastMouseX = x; lastMouseY = y; haveLastMouse = true;

                // Always keep core input updated (even if HUD consumed)
                switch (type) {
                    case MOUSE_MOVE, MOUSE_DRAG -> coreInput.pushEvent(inputmanager.moveTo(x, y, dx, dy));
                    case MOUSE_DOWN -> coreInput.pushEvent(inputmanager.mouseDown(mapMouseButton(button)));
                    case MOUSE_UP   -> coreInput.pushEvent(inputmanager.mouseUp(mapMouseButton(button)));
                    case MOUSE_WHEEL-> coreInput.pushEvent(inputmanager.wheel(wheelDelta));
                    default -> { /* ignore ENTER/EXIT for now */ }
                }

                // If HUD didn’t consume, your tools may still be hooked elsewhere.
                // They will likely need migration to read coreInput directly.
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

            // Frame lifecycle for core input
            coreInput.beginFrame();

            // Track size changes (also handled by callback)
            int ww = window.width();
            int hh = window.height();
            if (ww != winW || hh != winH) {
                winW = ww; winH = hh;
                onViewportResized(ww, hh);
            }

            // Update camera/tools — CameraController should now read from coreInput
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

            coreInput.endFrame();

            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }

        window.close();
    }

    /* ========= getters ========= */
    public CameraController  getCameraController() { return controller; }
    public CameraManager     getCameraManager()    { return cameraManager; }
    public SceneGraph        getSceneGraph()       { return scene; }
    public VPLayerManager    getLayerManager()     { return layers; }
    public EditorToolManager getToolManager()      { return tools; }
    public Camera            getCamera()           { return camera; }
    public SB2DCanvas        getRenderer()         { return renderer; }

    public GridSettings getGridSettings()  { return gridSettings; }
    public GridLayer    getGridLayer()     { return gridLayer; }
    public EditorLayer  getEditorLayer()   { return editorLayer; }

    public void setViewportBackground(int argb) {
        layers.setViewportBackgroundARGB(argb);
        gridLayer.setBackgroundARGB(argb);
        renderer.setBackgroundARGB(argb);
    }

    public void centerCameraOnOrigin() {
        cameraManager.centerOnOrigin();
    }

    // -----------------------
    // Normalization utilities
    // -----------------------

    private static String mapKeycode(int keycode, int modifiers) {
        // Minimal mapping; expand as needed
        // Alphas A–Z
        if (keycode >= 65 && keycode <= 90) {
            char c = (char) keycode;
            return "kb." + c; // kb.A ... kb.Z
        }

        // Digits 0–9
        if (keycode >= 48 && keycode <= 57) {
            int d = keycode - 48;
            return "kb.DIGIT" + d;
        }

        // Arrows (common VK codes; adjust if your Rig uses different codes)
        if (keycode == 37) return inputmanager.KB.LEFT;
        if (keycode == 38) return inputmanager.KB.UP;
        if (keycode == 39) return inputmanager.KB.RIGHT;
        if (keycode == 40) return inputmanager.KB.DOWN;

        // Common controls
        if (keycode == 16) return inputmanager.KB.SHIFT;
        if (keycode == 17) return inputmanager.KB.CTRL;
        if (keycode == 18) return inputmanager.KB.ALT;
        if (keycode == 27) return inputmanager.KB.ESC;
        if (keycode == 32) return inputmanager.KB.SPACE;
        if (keycode == 10 || keycode == 13) return inputmanager.KB.ENTER;

        // Plus / minus (US layout assumptions)
        if (keycode == 187) return inputmanager.KB.EQUAL;    // '=' / '+'
        if (keycode == 189) return inputmanager.KB.MINUS;    // '-' / '_'
        if (keycode == 107) return inputmanager.KB.NUM_PLUS; // numpad '+'
        if (keycode == 109) return inputmanager.KB.NUM_MINUS;// numpad '-'

        // Fallback: treat unknown as ESC-safe default to avoid NPE
        return inputmanager.KB.ESC;
    }

    private static String mapMouseButton(int button) {
        // Adjust if your Rig uses different button ids
        if (button == 1) return inputmanager.MS.LMB;
        if (button == 2) return inputmanager.MS.MMB;
        if (button == 3) return inputmanager.MS.RMB;
        // Fallback to LMB
        return inputmanager.MS.LMB;
    }
}
