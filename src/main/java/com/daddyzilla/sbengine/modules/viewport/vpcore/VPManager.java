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

import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPToolPanel;
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers.inputmanager;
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
    private final inputmanager coreInput = new inputmanager();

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

    public VPManager(VPConfig cfg) {
        this.config = cfg;

        // Shared camera
        this.cameraManager = new CameraManager(cfg.getWidth(), cfg.getHeight());
        this.camera        = cameraManager.getCamera();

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
                        coreInput.pushEvent(inputmanager.keyDown(mapKeycode(keycode, modifiers)));
                    } else if (type == RigCallbacks.KEY_RELEASE) {
                        coreInput.pushEvent(inputmanager.keyUp(mapKeycode(keycode, modifiers)));
                    }

                    // Route to tools (hotkeys)
                    tools.onKey(coreInput);

                    // Quick-exit on ESC
                    if (type == RigCallbacks.KEY_PRESS && keycode == 27) {
                        running[0] = false;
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

                    // feed sbinput
                    if (type == RigCallbacks.MOUSE_MOVE || type == RigCallbacks.MOUSE_DRAG) {
                        coreInput.pushEvent(inputmanager.moveTo(x, y, dx, dy));
                    } else if (type == RigCallbacks.MOUSE_DOWN) {
                        coreInput.pushEvent(inputmanager.mouseDown(mapMouseButton(button)));
                    } else if (type == RigCallbacks.MOUSE_UP) {
                        coreInput.pushEvent(inputmanager.mouseUp(mapMouseButton(button)));
                    } else if (type == RigCallbacks.MOUSE_WHEEL) {
                        coreInput.pushEvent(inputmanager.wheel(wheelDelta));
                    }

                    // Block tool interactions unless it's **exclusively** LMB
                    boolean lmb = (button == RigCallbacks.BUTTON_LEFT);
                    boolean rmbHeld = coreInput.is(inputmanager.MS.RMB);
                    boolean mmbHeld = coreInput.is(inputmanager.MS.MMB);

                    if (!hudConsumed) {
                        switch (type) {
                            case RigCallbacks.MOUSE_DOWN -> {
                                if (lmb && !rmbHeld && !mmbHeld) tools.onMousePressed(coreInput);
                            }
                            case RigCallbacks.MOUSE_UP -> {
                                if (lmb) tools.onMouseReleased(coreInput);
                            }
                            case RigCallbacks.MOUSE_MOVE, RigCallbacks.MOUSE_DRAG -> {
                                // Only treat as a drawing/placement drag if LMB is held and no pan buttons.
                                boolean lmbHeld = coreInput.is(inputmanager.MS.LMB);
                                if (lmbHeld && !rmbHeld && !mmbHeld) {
                                    tools.onMouseDragged(coreInput);
                                } else {
                                    // otherwise treat as move (for hover previews etc.)
                                    tools.onMouseMoved(coreInput);
                                }
                            }
                            case RigCallbacks.MOUSE_WHEEL -> {
                                // Wheel may be used by tools for brush size etc.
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

            // Window handle + keyboard focus
            hwnd = window.getHandle();
            winW = d.width;
            winH = d.height;
            window.requestFocus(); // ensure keys work without RMB clicking first

            long last = System.nanoTime();
            while (running[0]) {
                long now = System.nanoTime();
                float dt = (now - last) * 1e-9f;
                last = now;

                coreInput.beginFrame();

                int ww = Math.max(1, window.width());
                int hh = Math.max(1, window.height());
                if (ww != winW || hh != winH) {
                    winW = ww; winH = hh;
                    onViewportResized(ww, hh);
                }

                controller.update(dt);

                // keyboard moved/zoomed the camera → make sure we repaint
                renderer.markDirty();

                tools.update(coreInput, dt); // optional per-frame tool tick

                renderer.render(state, toolHUD);
                SBRawImage frame = renderer.getFrame();
                if (frame != null) {
                    Rig.present(hwnd, pixels(frame), width(frame), height(frame));
                }

                Rig.poll();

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
                case 48: return inputmanager.KB.DIGIT0;
                case 49: return inputmanager.KB.DIGIT1;
                case 50: return inputmanager.KB.DIGIT2;
                case 51: return inputmanager.KB.DIGIT3;
                case 52: return inputmanager.KB.DIGIT4;
                case 53: return inputmanager.KB.DIGIT5;
                case 54: return inputmanager.KB.DIGIT6;
                case 55: return inputmanager.KB.DIGIT7;
                case 56: return inputmanager.KB.DIGIT8;
                case 57: return inputmanager.KB.DIGIT9;
            }
        }

        // Arrows (VK codes)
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
        if (keycode == 187) return inputmanager.KB.EQUAL;     // '=' / '+'
        if (keycode == 189) return inputmanager.KB.MINUS;     // '-' / '_'
        if (keycode == 107) return inputmanager.KB.NUM_PLUS;  // numpad '+'
        if (keycode == 109) return inputmanager.KB.NUM_MINUS; // numpad '-'

        // Fallback
        return inputmanager.KB.ESC;
    }

    private static String mapMouseButton(int button) {
        if (button == RigCallbacks.BUTTON_LEFT)   return inputmanager.MS.LMB;
        if (button == RigCallbacks.BUTTON_RIGHT)  return inputmanager.MS.RMB;
        if (button == RigCallbacks.BUTTON_MIDDLE) return inputmanager.MS.MMB;
        return inputmanager.MS.LMB;
    }
}
