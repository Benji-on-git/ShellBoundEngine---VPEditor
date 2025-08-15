package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.rig.Rig;
import com.daddyzilla.rig.RigCallbacks;
import com.daddyzilla.rig.RigWindow;

import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraController;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers.GridLayer;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers.GridSettings;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.vpbaselayers.EditorLayer;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.SceneGraph;
import com.daddyzilla.sbengine.modules.viewport.vptools.PlacementTool;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;

import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPToolPanel;
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers.InputBindings;
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers.InputManager;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;

import static com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*;

public class VPManager {

    private static final int VIEWPORT_BG_ARGB = 0xFF3C3C3C;
    private static final int BASE_GRID_SIZE   = 32;

    private final VPConfig config;
    private final VPState  state = new VPState();

    // Camera
    private final CameraManager    cameraManager;
    private final Camera           camera;

    // Input
    private final InputManager coreInput = new InputManager();
    private final CameraController controller;

    // Scene / layers / renderer
    private final VPLayerManager layers = new VPLayerManager();
    private final SceneGraph     scene;
    private final SB2DCanvas     renderer;

    // Base layers + shared grid state
    private final GridSettings gridSettings = new GridSettings();
    private final GridLayer    gridLayer;
    private final EditorLayer  editorLayer;

    // Tools
    private final EditorToolManager tools = new EditorToolManager();
    private final PlacementTool     placementTool;

    // HUD overlays (AWT-free)
    private final VPToolPanel toolHUD;

    // RIG window
    private RigWindow window;
    private long hwnd = 0L;
    private int winW, winH;
    private final boolean[] running = { true };

    // Mouse tracking for dx/dy
    private int lastMouseX = 0, lastMouseY = 0;
    private boolean haveLastMouse = false;

    // Borderless toggle (F11)
    private boolean borderless = false;

    public VPManager(VPConfig cfg) {
        this.config = cfg;

        // Camera
        this.cameraManager = new CameraManager(cfg.getWidth(), cfg.getHeight());
        this.camera        = cameraManager.getCamera();

        // Input mappings (viewport defaults)
        InputBindings.configureViewportDefaults(coreInput);

        this.controller    = new CameraController(camera, coreInput, cfg.getWidth(), cfg.getHeight());

        // Scene shares camera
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

        // Tools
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
        int w = Math.max(1, width);
        int h = Math.max(1, height);
        cameraManager.resize(w, h);
        controller.updateViewportSize(w, h);
        renderer.resize(w, h);
    }

    public void launch() {
        // Ensure native is ready before any RigWindow calls
        Rig.init();

        try {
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
                    if (type == RigCallbacks.KEY_PRESS) {
                        coreInput.pushEvent(InputManager.keyDown(mapKeycode(keycode, modifiers)));
                    } else if (type == RigCallbacks.KEY_RELEASE) {
                        coreInput.pushEvent(InputManager.keyUp(mapKeycode(keycode, modifiers)));
                    }

                    // Route to tools (hotkeys)
                    tools.onKey(coreInput);

                    // Quick-exit on ESC
                    if (type == RigCallbacks.KEY_PRESS && keycode == 27) {
                        running[0] = false;
                    }

                    // F11 toggles borderless fullscreen
                    if (type == RigCallbacks.KEY_PRESS && keycode == 122 /* VK_F11 */) {
                        borderless = !borderless;
                        window.setDecorated(!borderless); // false => borderless
                        window.maximize();                 // fit monitor after style change
                        window.requestFocus();             // ensure keyboard focus
                    }
                }

                @Override
                public void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos) {
                    // HUD first; may consume
                    boolean hudConsumed = toolHUD.onMouse(type, x, y, button, wheelDelta, modifiers, timeNanos);

                    // deltas
                    int dx = haveLastMouse ? (x - lastMouseX) : 0;
                    int dy = haveLastMouse ? (y - lastMouseY) : 0;
                    lastMouseX = x; lastMouseY = y; haveLastMouse = true;

                    // ---- Normalize into input events (single switch; no duplicates) ----
                    switch (type) {
                        case RigCallbacks.MOUSE_MOVE:
                        case RigCallbacks.MOUSE_DRAG:
                            coreInput.pushEvent(InputManager.moveTo(x, y, dx, dy));
                            break;

                        case RigCallbacks.MOUSE_DOWN:
                            coreInput.pushEvent(InputManager.mouseDown(mapMouseButton(button)));
                            if (button == RigCallbacks.BUTTON_MIDDLE) {
                                // TODO(MMB feature): toggle camera speed/zoom profile here in a future change
                                // e.g., speedBoost = !speedBoost; controller.set...(...)
                            }
                            break;

                        case RigCallbacks.MOUSE_UP:
                            coreInput.pushEvent(InputManager.mouseUp(mapMouseButton(button)));
                            break;

                        case RigCallbacks.MOUSE_WHEEL:
                            // Keep absolute mouse position in sync so zoom anchors under cursor
                            coreInput.pushEvent(InputManager.moveTo(x, y, 0f, 0f));
                            coreInput.pushEvent(InputManager.wheel(wheelDelta));
                            break;

                        case RigCallbacks.MOUSE_ENTER:
                        case RigCallbacks.MOUSE_EXIT:
                            // no-op for input state; HUD already notified
                            break;
                    }

                    // ---- Tool routing (block unless it's exclusively LMB) ----
                    if (!hudConsumed) {
                        boolean lmb = (button == RigCallbacks.BUTTON_LEFT);
                        boolean rmbHeld = coreInput.is(InputManager.MS.RMB);
                        boolean mmbHeld = coreInput.is(InputManager.MS.MMB);

                        switch (type) {
                            case RigCallbacks.MOUSE_DOWN -> {
                                if (lmb && !rmbHeld && !mmbHeld) tools.onMousePressed(coreInput);
                            }
                            case RigCallbacks.MOUSE_UP -> {
                                if (lmb) tools.onMouseReleased(coreInput);
                            }
                            case RigCallbacks.MOUSE_MOVE, RigCallbacks.MOUSE_DRAG -> {
                                boolean lmbHeld = coreInput.is(InputManager.MS.LMB);
                                if (lmbHeld && !rmbHeld && !mmbHeld) {
                                    tools.onMouseDragged(coreInput);
                                } else {
                                    tools.onMouseMoved(coreInput);
                                }
                            }
                            case RigCallbacks.MOUSE_WHEEL -> {
                                // Keep absolute mouse for proper anchor
                                coreInput.pushEvent(InputManager.moveTo(x, y, 0f, 0f));

                                // Normalize RAW Windows delta: 120 per notch, but allow fractional for hi-res wheels
                                float steps = wheelDelta / 120.0f;

                                coreInput.pushEvent(InputManager.wheel(steps));
                                tools.onMouseMoved(coreInput);
                            }
                            default -> { }
                        }
                    }
                }

                @Override
                public void onResize(int w, int h) {
                    onViewportResized(w, h);
                }
            });

            // Bordered fullscreen by default
            window.maximize();
            window.requestFocus(); // ensure keys work without clicking first

            // Window handle
            hwnd = window.getHandle();
            winW = d.width;
            winH = d.height;

            long last = System.nanoTime();
            while (running[0]) {
                long now = System.nanoTime();
                float dt = (now - last) * 1e-9f;
                last = now;

                coreInput.beginFrame();

                // Pump native events FIRST so this frame sees them
                Rig.poll();

                // Apply resize events produced by WM_SIZE
                int ww = Math.max(1, window.width());
                int hh = Math.max(1, window.height());
                if (ww != winW || hh != winH) {
                    winW = ww; winH = hh;
                    onViewportResized(ww, hh);
                }

                // Now read input for this frame
                boolean camChanged = controller.update(dt);
                if (camChanged) {
                    renderer.markDirty();
                }

                tools.update(coreInput, dt);

                renderer.render(state, toolHUD);
                SBRawImage frame = renderer.getFrame();
                if (frame != null) {
                    Rig.present(hwnd, pixels(frame), width(frame), height(frame));
                }

                coreInput.endFrame();

                try { Thread.sleep(1); } catch (InterruptedException ignored) {}
            }

            window.close();
        } finally {
            Rig.shutdown();
        }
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
        // Alphas A–Z
        if (keycode >= 65 && keycode <= 90) {
            char c = (char) keycode;
            return "kb." + c; // kb.A ... kb.Z
        }

        // Digits 0–9
        if (keycode >= 48 && keycode <= 57) {
            switch (keycode) {
                case 48: return InputManager.KB.DIGIT0;
                case 49: return InputManager.KB.DIGIT1;
                case 50: return InputManager.KB.DIGIT2;
                case 51: return InputManager.KB.DIGIT3;
                case 52: return InputManager.KB.DIGIT4;
                case 53: return InputManager.KB.DIGIT5;
                case 54: return InputManager.KB.DIGIT6;
                case 55: return InputManager.KB.DIGIT7;
                case 56: return InputManager.KB.DIGIT8;
                case 57: return InputManager.KB.DIGIT9;
            }
        }

        // Arrows (VK codes)
        if (keycode == 37) return InputManager.KB.LEFT;
        if (keycode == 38) return InputManager.KB.UP;
        if (keycode == 39) return InputManager.KB.RIGHT;
        if (keycode == 40) return InputManager.KB.DOWN;

        // Common controls
        if (keycode == 16) return InputManager.KB.SHIFT;
        if (keycode == 17) return InputManager.KB.CTRL;
        if (keycode == 18) return InputManager.KB.ALT;
        if (keycode == 27) return InputManager.KB.ESC;
        if (keycode == 32) return InputManager.KB.SPACE;
        if (keycode == 10 || keycode == 13) return InputManager.KB.ENTER;

        // Plus / minus (US layout assumptions)
        if (keycode == 187) return InputManager.KB.EQUAL;     // '=' / '+'
        if (keycode == 189) return InputManager.KB.MINUS;     // '-' / '_'
        if (keycode == 107) return InputManager.KB.NUM_PLUS;  // numpad '+'
        if (keycode == 109) return InputManager.KB.NUM_MINUS; // numpad '-'

        // Fallback
        return InputManager.KB.ESC;
    }

    private static String mapMouseButton(int button) {
        if (button == RigCallbacks.BUTTON_LEFT)   return InputManager.MS.LMB;
        if (button == RigCallbacks.BUTTON_RIGHT)  return InputManager.MS.RMB;
        if (button == RigCallbacks.BUTTON_MIDDLE) return InputManager.MS.MMB;
        return InputManager.MS.LMB;
    }
}
