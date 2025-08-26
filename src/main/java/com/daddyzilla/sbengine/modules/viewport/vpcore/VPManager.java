package com.daddyzilla.sbengine.modules.viewport.vpcore;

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

import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbcompositor.SB2DCanvas;

import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputBindings;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CameraController;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;

import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasHost;
import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasMode;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;

import com.daddyzilla.sbengine.sbcore.assets.AssetPack;
import com.daddyzilla.sbengine.sbcore.assets.icons.loaders.PngLoader;

import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge.GpuPresentSurface;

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

    // GPU window
    private GpuPresentSurface surface;
    private volatile boolean running = true;

    // Mouse tracking for dx/dy
    private int lastMouseX = 0, lastMouseY = 0;
    private boolean haveLastMouse = false;

    // Borderless toggle (F11)
    private boolean borderless = false;

    // ===== Canvas host (tile/free) =====
    private CanvasHost canvasHost;
    private CoreLayerContract activeCanvasLayerInScene = null;

    // --- tiny debug limiter so we don't spam the console
    private static final boolean DEBUG_INPUT = true;
    private int dbgKeyLeft   = 25;
    private int dbgMouseLeft = 25;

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
        RawImage canvasIcon = safeLoadIconFromFile(iconPath); // uses SBPngLoader.load(byte[])

        AssetPack pack = new AssetPack();
        if (canvasIcon != null) {
            // Register both keys for the toggle
            pack.addIcon("icons/ui_actions/CanvasMode/TILED", canvasIcon);
            pack.addIcon("icons/ui_actions/CanvasMode/FREE",  canvasIcon);
        }

        // Typed assets provider for VPEditorFrame
        VPEditorFrame.Assets assets = new VPEditorFrame.Assets() {
            @Override public RawImage get(String key) {
                RawImage img = pack.getIcon(key);
                if (img != null) return img;
                if ("icons/ui_actions/CanvasMode/FREE".equals(key)) {
                    return pack.getIcon("icons/ui_actions/CanvasMode/TILED");
                }
                return null;
            }
        };

        this.editor = new VPEditorFrame(
            this,
            new VPEditorFrame.RigBridge() {
                @Override
                public void drawText(RawImage dst, int x, int y, String str, int argb) {
                    text.drawYCentered(dst, x, y, str, text.getDefaultScale(), argb);
                }
                @Override public String  prompt(String title, String initial) { return null; }
                @Override public boolean confirm(String message)              { return false; }
                @Override public void    requestRepaint()                     { renderer.markDirty(); }
            },
            assets
        );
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
    // Viewport lifecycle (GPU window)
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
        // Open GPU window
        surface = new GpuPresentSurface("SBEngine Viewport (GPU)", config.getWidth(), config.getHeight());
        surface.setBackgroundARGB(VIEWPORT_BG_ARGB);

        // Keep canvas sized with window
        surface.onResize(sfc -> onViewportResized(sfc.getLogicalWidth(), sfc.getLogicalHeight()));

        // ---- KEYBOARD → InputManager
        surface.setKeyHandler((type, keycode, mods) -> {
            if (DEBUG_INPUT && dbgKeyLeft-- > 0) {
                System.out.printf("[GPU] Key type=%d code=%d mods=%d%n", type, keycode, mods);
            }
            // Convention: 1=press, 2=release (handle accidental 0 as press too)
            boolean press   = (type == 1 || type == 0);
            boolean release = (type == 2);

            if (press) {
                coreInput.pushEvent(InputManager.keyDown(mapKeycode(keycode, mods)));
                // ESC (GLFW 256) or legacy 27
                if (keycode == 256 || keycode == 27) running = false;

                // F11 (GLFW F1=290 → F11=301). Also accept legacy 122.
                if (keycode == 301 || keycode == 122) {
                    borderless = !borderless;
                    surface.setDecorated(!borderless);
                    surface.maximize();
                    surface.requestFocus();
                }
            }
            if (release) {
                coreInput.pushEvent(InputManager.keyUp(mapKeycode(keycode, mods)));
            }
            tools.onKey(coreInput);
        });

        // ---- MOUSE → InputManager (+ HUD + tools)
        surface.setMouseHandler((type, x, y, button, wheelDelta, mods, timeNanos) -> {
            if (DEBUG_INPUT && dbgMouseLeft-- > 0) {
                System.out.printf("[GPU] Mouse type=%d x=%d y=%d btn=%d wheel=%d mods=%d%n",
                        type, x, y, button, wheelDelta, mods);
            }

            boolean hudConsumed = toolHUD.onMouse(type, x, y, button, wheelDelta, mods, timeNanos);

            int dx = haveLastMouse ? (x - lastMouseX) : 0;
            int dy = haveLastMouse ? (y - lastMouseY) : 0;
            lastMouseX = x; lastMouseY = y; haveLastMouse = true;

            // 0=move, 4=drag in our bridge. If your bridge uses 0/1 for move/drag,
            // the next line still works because we always feed move deltas.
            if (type == 0 /*move*/ || type == 4 /*drag*/) {
                coreInput.pushEvent(InputManager.moveTo(x, y, dx, dy));
            }

            switch (type) {
                case 1 -> { // down
                    // snap focus on first click (Windows can steal focus on create)
                    surface.requestFocus();
                    coreInput.pushEvent(InputManager.mouseDown(mapMouseButton(button)));
                }
                case 2 -> coreInput.pushEvent(InputManager.mouseUp(mapMouseButton(button))); // up
                case 3 -> { /* wheel handled below */ }
                default -> {}
            }

            if (!hudConsumed) {
                boolean lmbHeld = coreInput.is(InputManager.MS.LMB);
                boolean rmbHeld = coreInput.is(InputManager.MS.RMB);
                boolean mmbHeld = coreInput.is(InputManager.MS.MMB);

                switch (type) {
                    case 1 -> { // down
                        if (button == 0 /* LMB */ && !rmbHeld && !mmbHeld) tools.onMousePressed(coreInput);
                    }
                    case 2 -> { // up
                        if (button == 0 /* LMB */) tools.onMouseReleased(coreInput);
                    }
                    case 0, 4 -> { // move/drag
                        if (lmbHeld && !rmbHeld && !mmbHeld) tools.onMouseDragged(coreInput);
                        else tools.onMouseMoved(coreInput);
                    }
                    case 3 -> { // wheel
                        // Accept both Windows-style ±120 and GLFW-style ±1 steps
                        float steps = (Math.abs(wheelDelta) >= 100) ? (wheelDelta / 120.0f) : (float) wheelDelta;
                        coreInput.pushEvent(InputManager.moveTo(x, y, 0f, 0f)); // keep hover current
                        coreInput.pushEvent(InputManager.wheel(steps));
                        tools.onMouseMoved(coreInput);
                    }
                    default -> {}
                }
            }

            if (editor != null) {
                switch (type) {
                    case 0, 4 -> editor.onMouseMove(x, y);
                    case 1     -> editor.onMouseDown(x, y, button);
                    case 2     -> editor.onMouseUp(x, y, button);
                    case 3     -> {
                        int steps = (Math.abs(wheelDelta) >= 100)
                                ? Math.round(wheelDelta / 120.0f)
                                : wheelDelta;
                        if (steps != 0) editor.onMouseScroll(x, y, steps * 48);
                    }
                    default -> {}
                }
            }
        });

        surface.maximize();
        surface.requestFocus();

        // Tools
        renderer.init(config);
        tools.register(placementTool);
        tools.activate("Placement");

        long last = System.nanoTime();
        while (running && !surface.shouldClose()) {
            long now = System.nanoTime();
            float dt = (now - last) * 1e-9f;
            last = now;

            coreInput.beginFrame();

            boolean camChanged = controller.update(dt);
            if (camChanged) renderer.markDirty();

            tools.update(coreInput, dt);

            renderer.render(state, toolHUD);

            RawImage frame = renderer.getFrame();
            if (frame != null) {
                if (editor != null) editor.drawOverlays(frame);
                surface.present(frame); // GPU blit of CPU canvas into the window
            }

            coreInput.endFrame();

            surface.pollEvents();
            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }

        surface.close();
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

    // Accept both GLFW and legacy VK-like ranges
    private static String mapKeycode(int keycode, int mods) {
        // Letters (GLFW uses ASCII for A..Z)
        if (keycode >= 65 && keycode <= 90) {
            char c = (char) keycode;
            return "kb." + c;
        }
        // Digits (main row)
        if (keycode >= 48 && keycode <= 57) {
            return switch (keycode) {
                case 48 -> InputManager.KB.DIGIT0;
                case 49 -> InputManager.KB.DIGIT1;
                case 50 -> InputManager.KB.DIGIT2;
                case 51 -> InputManager.KB.DIGIT3;
                case 52 -> InputManager.KB.DIGIT4;
                case 53 -> InputManager.KB.DIGIT5;
                case 54 -> InputManager.KB.DIGIT6;
                case 55 -> InputManager.KB.DIGIT7;
                case 56 -> InputManager.KB.DIGIT8;
                case 57 -> InputManager.KB.DIGIT9;
                default -> InputManager.KB.ESC;
            };
        }

        // Arrows: GLFW (262..265), legacy (37..40)
        if (keycode == 262 || keycode == 39) return InputManager.KB.RIGHT;
        if (keycode == 263 || keycode == 37) return InputManager.KB.LEFT;
        if (keycode == 264 || keycode == 40) return InputManager.KB.DOWN;
        if (keycode == 265 || keycode == 38) return InputManager.KB.UP;

        // Modifiers (handle left/right)
        if (keycode == 340 || keycode == 344 || keycode == 16) return InputManager.KB.SHIFT;
        if (keycode == 341 || keycode == 345 || keycode == 17) return InputManager.KB.CTRL;
        if (keycode == 342 || keycode == 346 || keycode == 18) return InputManager.KB.ALT;

        // Common
        if (keycode == 256 || keycode == 27) return InputManager.KB.ESC;    // ESC
        if (keycode == 32) return InputManager.KB.SPACE;                    // SPACE
        if (keycode == 257 || keycode == 10 || keycode == 13) return InputManager.KB.ENTER; // ENTER
        if (keycode == 61 || keycode == 187) return InputManager.KB.EQUAL;  // '='
        if (keycode == 45 || keycode == 189) return InputManager.KB.MINUS;  // '-'
        if (keycode == 334) return InputManager.KB.NUM_PLUS;                // KP '+'
        if (keycode == 333) return InputManager.KB.NUM_MINUS;               // KP '-'

        return InputManager.KB.ESC;
    }

    private static String mapMouseButton(int button) {
        // GLFW: 0 LMB, 1 RMB, 2 MMB
        if (button == 0) return InputManager.MS.LMB;
        if (button == 1) return InputManager.MS.RMB;
        if (button == 2) return InputManager.MS.MMB;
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

    private static RawImage safeLoadIconFromFile(String path) {
        try {
            if (path == null) return null;
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            return PngLoader.load(bytes); // <- correct API
        } catch (Exception ignored) {
            return null;
        }
    }
}
