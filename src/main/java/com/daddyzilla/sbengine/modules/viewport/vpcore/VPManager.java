package com.daddyzilla.sbengine.modules.viewport.vpcore;

import static com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*;

import com.daddyzilla.rig.Rig;
import com.daddyzilla.rig.RigCallbacks;
import com.daddyzilla.rig.RigWindow;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraManager;

import com.daddyzilla.sbengine.modules.viewport.vpoverlays.world.grid.GridLayer;
import com.daddyzilla.sbengine.modules.viewport.vpoverlays.world.layer.GroundLayer;
import com.daddyzilla.sbengine.modules.viewport.vpsettings.grid.GridConfig;

import com.daddyzilla.sbengine.modules.viewport.vptools.PlacementTool;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;

import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPToolPanel;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell.VPEditorFrame;
import com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers.TextManager;

import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputBindings;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CameraController;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;

import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasHost;
import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasMode;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;

import com.daddyzilla.sbengine.sbcore.assets.AssetPack;
import com.daddyzilla.sbengine.sbcore.assets.icons.loaders.SBPngLoader;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

public class VPManager {

    private static final int VIEWPORT_BG_ARGB = 0xFF3C3C3C;
    private static final int BASE_GRID_SIZE   = 32;

    private final VPConfig config;
    private final VPState  state = new VPState();

    // Camera
    private final CameraManager       cameraManager;
    private final CoreCameraContract  camera;

    // Input
    private final InputManager coreInput = new InputManager();
    private final CameraController controller;

    // Scene / layers / renderer
    private final CoreLayerManager layers = new CoreLayerManager();
    private final CoreSceneGraph2D scene;
    private final SB2DCanvas       renderer;

    // Base layers + shared grid state
    private final GridConfig gridSettings = new GridConfig();
    private final GridLayer  gridLayer;
    private final GroundLayer editorLayer;

    // Tools
    private final EditorToolManager tools = new EditorToolManager();
    private final PlacementTool     placementTool;

    // HUD overlays (AWT-free)
    private final VPToolPanel toolHUD;

    // Text pipeline manager (bitmap font via SBTextRenderer)
    private final TextManager text = new TextManager();

    // Layers panel overlay
    private final VPEditorFrame editor;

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

    // ===== Canvas host (tile/free) =====
    private CanvasHost canvasHost;
    private CoreLayerContract activeCanvasLayerInScene = null;

    public VPManager(VPConfig cfg) {
        this.config = cfg;

        // Camera
        this.cameraManager = new CameraManager(cfg.getWidth(), cfg.getHeight());
        this.camera        = cameraManager.getCamera();

        // Input mappings (viewport defaults)
        InputBindings.configureViewportDefaults(coreInput);
        this.controller = new CameraController(camera, coreInput, cfg.getWidth(), cfg.getHeight());

        // Scene
        this.scene = new CoreSceneGraph2D();

        // Grid settings
        gridSettings.gridSize = BASE_GRID_SIZE;
        gridSettings.enabled  = true;
        gridSettings.showAxis = true;

        // Base layers
        this.gridLayer   = new GridLayer("GridLayer", gridSettings, VIEWPORT_BG_ARGB);
        this.editorLayer = new GroundLayer("EditorLayer");

        layers.addLayer(gridLayer);
        layers.addLayer(editorLayer);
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
        sb.setDirtyRectanglesEnabled(false);
        sb.resize(cfg.getWidth(), cfg.getHeight());
        this.renderer = sb;

        // HUD overlays
        this.toolHUD = new VPToolPanel(tools).at(12, 12).size(140, 28);

        // Text defaults
        text.setDefaults(2, 0xFFEFEFEF);

        // ---------------- ASSETS via sbcore AssetPack ----------------
        String abs = "C:\\Users\\benja\\OneDrive\\Desktop\\ShellBound\\ShellBoundEngine\\src\\main\\java\\com\\daddyzilla\\sbengine\\sbcore\\assets\\icons\\ui_actions\\png\\CanvasMode.png";
        String rel = "src/main/java/com/daddyzilla/sbengine/sbcore/assets/icons/ui_actions/png/CanvasMode.png";
        String iconPath = firstExisting(abs, rel);
        SBRawImage canvasIcon = safeLoadIconFromFile(iconPath); // uses SBPngLoader.load(byte[])

        AssetPack pack = new AssetPack();
        if (canvasIcon != null) {
            // Register both keys for the toggle
            pack.addIcon("icons/ui_actions/CanvasMode/TILED", canvasIcon);
            pack.addIcon("icons/ui_actions/CanvasMode/FREE",  canvasIcon);
        }

        // Typed assets provider for VPEditorFrame (assumes VPEditorFrame only has the Assets ctor)
        VPEditorFrame.Assets assets = new VPEditorFrame.Assets() {
            @Override public SBRawImage get(String key) {
                SBRawImage img = pack.getIcon(key);
                if (img != null) return img;
                // simple fallback if only one icon exists
                if ("icons/ui_actions/CanvasMode/FREE".equals(key)) {
                    return pack.getIcon("icons/ui_actions/CanvasMode/TILED");
                }
                return null;
            }
        };

        // Layers overlay (VPEditorFrame)
        this.editor = new VPEditorFrame(
            this,
            new VPEditorFrame.RigBridge() {
                @Override
                public void drawText(SBRawImage dst, int x, int y, String str, int argb) {
                    text.drawYCentered(dst, x, y, str, text.getDefaultScale(), argb);
                }
                @Override public String  prompt(String title, String initial) { return null; }
                @Override public boolean confirm(String message)              { return false; }
                @Override public void    requestRepaint()                     { renderer.markDirty(); }
            },
            assets
        );
        // -------------------------------------------------------------
    }

    // =========================
    // Canvas host wiring
    // =========================

    public CanvasHost getCanvasHost() { return canvasHost; }

    public void setCanvasHost(CanvasHost host) {
        this.canvasHost = java.util.Objects.requireNonNull(host, "canvasHost");
        syncActiveCanvasLayerWithScene();
    }

    public void setCanvasMode(CanvasMode mode) {
        if (canvasHost != null) {
            canvasHost.setMode(mode != null ? mode : CanvasMode.TILED);
            syncActiveCanvasLayerWithScene();
        }
    }

    public CanvasMode getCanvasMode() {
        return (canvasHost != null) ? canvasHost.getMode() : CanvasMode.TILED;
    }

    public CoreLayerContract getActiveCanvasLayer() {
        return (canvasHost != null) ? canvasHost.getActiveLayer() : null;
    }

    private void syncActiveCanvasLayerWithScene() {
        CoreLayerContract desired = getActiveCanvasLayer();
        if (activeCanvasLayerInScene == desired) return;

        if (activeCanvasLayerInScene != null) {
            scene.removeLayer(activeCanvasLayerInScene);
            activeCanvasLayerInScene = null;
        }
        if (desired != null) {
            scene.addLayer(desired);
            activeCanvasLayerInScene = desired;
        }
        renderer.markDirty();
    }

    // =========================
    // Viewport lifecycle
    // =========================

    public void onViewportResized(int width, int height) {
        int w = Math.max(1, width);
        int h = Math.max(1, height);
        cameraManager.resize(w, h);
        controller.updateViewportSize(w, h);
        renderer.resize(w, h);
        if (editor != null) editor.resize(w, h);
    }

    public void launch() {
        Rig.init();
        try {
            renderer.init(config);
            tools.register(placementTool);
            tools.activate("Placement");

            RigWindow.Desc d = new RigWindow.Desc();
            d.title = "SBEngine Viewport";
            d.width = config.getWidth();
            d.height = config.getHeight();
            d.resizable = true;
            d.visible = true;

            window = new RigWindow(d, new RigCallbacks() {
                @Override
                public void onKey(int type, int keycode, int modifiers, long timeNanos) {
                    if (type == RigCallbacks.KEY_PRESS) {
                        coreInput.pushEvent(InputManager.keyDown(mapKeycode(keycode, modifiers)));
                    } else if (type == RigCallbacks.KEY_RELEASE) {
                        coreInput.pushEvent(InputManager.keyUp(mapKeycode(keycode, modifiers)));
                    }

                    tools.onKey(coreInput);

                    if (type == RigCallbacks.KEY_PRESS && keycode == 27) {
                        running[0] = false;
                    }

                    if (type == RigCallbacks.KEY_PRESS && keycode == 122 /* F11 */) {
                        borderless = !borderless;
                        window.setDecorated(!borderless);
                        window.maximize();
                        window.requestFocus();
                    }
                }

                @Override
                public void onMouse(int type, int x, int y, int button, int wheelDelta, int modifiers, long timeNanos) {
                    boolean hudConsumed = toolHUD.onMouse(type, x, y, button, wheelDelta, modifiers, timeNanos);

                    int dx = haveLastMouse ? (x - lastMouseX) : 0;
                    int dy = haveLastMouse ? (y - lastMouseY) : 0;
                    lastMouseX = x; lastMouseY = y; haveLastMouse = true;

                    if (type == RigCallbacks.MOUSE_MOVE || type == RigCallbacks.MOUSE_DRAG) {
                        coreInput.pushEvent(InputManager.moveTo(x, y, dx, dy));
                    }

                    switch (type) {
                        case RigCallbacks.MOUSE_DOWN:
                            coreInput.pushEvent(InputManager.mouseDown(mapMouseButton(button)));
                            break;
                        case RigCallbacks.MOUSE_UP:
                            coreInput.pushEvent(InputManager.mouseUp(mapMouseButton(button)));
                            break;
                        case RigCallbacks.MOUSE_WHEEL:
                            break;
                        default:
                            break;
                    }

                    if (!hudConsumed) {
                        boolean lmbHeld = coreInput.is(InputManager.MS.LMB);
                        boolean rmbHeld = coreInput.is(InputManager.MS.RMB);
                        boolean mmbHeld = coreInput.is(InputManager.MS.MMB);

                        switch (type) {
                            case RigCallbacks.MOUSE_DOWN:
                                if (button == RigCallbacks.BUTTON_LEFT && !rmbHeld && !mmbHeld) {
                                    tools.onMousePressed(coreInput);
                                }
                                break;
                            case RigCallbacks.MOUSE_UP:
                                if (button == RigCallbacks.BUTTON_LEFT) {
                                    tools.onMouseReleased(coreInput);
                                }
                                break;
                            case RigCallbacks.MOUSE_MOVE:
                            case RigCallbacks.MOUSE_DRAG:
                                if (lmbHeld && !rmbHeld && !mmbHeld) {
                                    tools.onMouseDragged(coreInput);
                                } else {
                                    tools.onMouseMoved(coreInput);
                                }
                                break;
                            case RigCallbacks.MOUSE_WHEEL:
                                float steps = wheelDelta / 120.0f;
                                coreInput.pushEvent(InputManager.moveTo(x, y, 0f, 0f));
                                coreInput.pushEvent(InputManager.wheel(steps));
                                tools.onMouseMoved(coreInput);
                                break;
                            default:
                                break;
                        }
                    }

                    if (editor != null) {
                        switch (type) {
                            case RigCallbacks.MOUSE_MOVE:
                            case RigCallbacks.MOUSE_DRAG:
                                editor.onMouseMove(x, y);
                                break;
                            case RigCallbacks.MOUSE_DOWN:
                                editor.onMouseDown(x, y, button);
                                break;
                            case RigCallbacks.MOUSE_UP:
                                editor.onMouseUp(x, y, button);
                                break;
                            case RigCallbacks.MOUSE_WHEEL: {
                                int steps = Math.round(wheelDelta / 120.0f);
                                if (steps != 0) editor.onMouseScroll(x, y, steps * 48);
                                break;
                            }
                            default:
                                break;
                        }
                    }
                }

                @Override
                public void onResize(int w, int h) {
                    onViewportResized(w, h);
                }
            });

            window.maximize();
            window.requestFocus();

            hwnd = window.getHandle();
            winW = d.width;
            winH = d.height;

            long last = System.nanoTime();
            while (running[0]) {
                long now = System.nanoTime();
                float dt = (now - last) * 1e-9f;
                last = now;

                coreInput.beginFrame();
                Rig.poll();

                int ww = Math.max(1, window.width());
                int hh = Math.max(1, window.height());
                if (ww != winW || hh != winH) {
                    winW = ww; winH = hh;
                    onViewportResized(ww, hh);
                }

                boolean camChanged = controller.update(dt);
                if (camChanged) renderer.markDirty();

                tools.update(coreInput, dt);

                renderer.render(state, toolHUD);

                SBRawImage frame = renderer.getFrame();
                if (frame != null) {
                    if (editor != null) editor.drawOverlays(frame);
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
    public CoreRenderable2D  getSceneGraph()       { return scene; }
    public CoreLayerManager  getLayerManager()     { return layers; }
    public EditorToolManager getToolManager()      { return tools; }
    public CoreCameraContract getCamera()          { return camera; }
    public SB2DCanvas        getRenderer()         { return renderer; }

    public GridConfig getGridSettings()  { return gridSettings; }
    public GridLayer  getGridLayer()     { return gridLayer; }
    public GroundLayer getEditorLayer()  { return editorLayer; }

    public void setViewportBackground(int argb) {
        layers.setViewportBackgroundARGB(argb);
        gridLayer.setBackgroundARGB(argb);
        renderer.setBackgroundARGB(argb);
    }

    public void centerCameraOnOrigin() { cameraManager.centerOnOrigin(); }

    private static String mapKeycode(int keycode, int modifiers) {
        if (keycode >= 65 && keycode <= 90) {
            char c = (char) keycode;
            return "kb." + c;
        }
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
        if (keycode == 37) return InputManager.KB.LEFT;
        if (keycode == 38) return InputManager.KB.UP;
        if (keycode == 39) return InputManager.KB.RIGHT;
        if (keycode == 40) return InputManager.KB.DOWN;

        if (keycode == 16) return InputManager.KB.SHIFT;
        if (keycode == 17) return InputManager.KB.CTRL;
        if (keycode == 18) return InputManager.KB.ALT;
        if (keycode == 27) return InputManager.KB.ESC;
        if (keycode == 32) return InputManager.KB.SPACE;
        if (keycode == 10 || keycode == 13) return InputManager.KB.ENTER;

        if (keycode == 187) return InputManager.KB.EQUAL;
        if (keycode == 189) return InputManager.KB.MINUS;
        if (keycode == 107) return InputManager.KB.NUM_PLUS;
        if (keycode == 109) return InputManager.KB.NUM_MINUS;

        return InputManager.KB.ESC;
    }

    private static String mapMouseButton(int button) {
        if (button == RigCallbacks.BUTTON_LEFT)   return InputManager.MS.LMB;
        if (button == RigCallbacks.BUTTON_RIGHT)  return InputManager.MS.RMB;
        if (button == RigCallbacks.BUTTON_MIDDLE) return InputManager.MS.MMB;
        return InputManager.MS.LMB;
    }

    // -----------------------
    // Local helpers
    // -----------------------
    private static String firstExisting(String... candidates) {
        for (String c : candidates) {
            if (c == null || c.isEmpty()) continue;
            File f = new File(c);
            if (f.exists() && f.isFile()) return f.getPath();
        }
        return (candidates.length > 0) ? candidates[0] : null;
    }

    private static SBRawImage safeLoadIconFromFile(String path) {
        try {
            if (path == null) return null;
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            return SBPngLoader.load(bytes); // <- correct API
        } catch (Exception ignored) {
            return null;
        }
    }
}
