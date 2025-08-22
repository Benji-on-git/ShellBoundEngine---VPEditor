/**
 * ============================================================
 *  SBEngine – CanvasController
 * ============================================================
 *  Layer: Frameworks / CoreCanvas
 *
 *  Purpose
 *  -------
 *  Minimal controller that manages the active canvas layer within
 *  a {@link CoreSceneGraph2D}. Allows seamless switching between
 *  different canvas modes (e.g. tiled vs. free-draw) and ensures
 *  the scene graph always references the correct active layer.
 *
 *  What it does
 *  ------------
 *  • Holds a reference to:
 *      - {@link CoreSceneGraph2D} scene graph
 *      - {@link CanvasHost} which owns the canvas layers
 *      - {@code canvasIndex} position in the scene graph where the
 *        active canvas layer resides
 *      - {@link ToolSwitcher} callback for activating tool palettes
 *
 *  • Provides methods to:
 *      - {@link #ensureActiveLayerInScene()} → Replace the scene graph’s
 *        layer at {@code canvasIndex} with the host’s active layer.
 *      - {@link #getMode()} → Retrieve the current canvas mode.
 *      - {@link #switchMode(CanvasMode)} → Switch between modes, update
 *        the active layer in the scene, and notify the tool switcher.
 *
 *  Usage
 *  -----
 *  Typical usage in an editor setup:
 *
 *    CanvasController cc = new CanvasController(scene, host, 0, toolSwitcher);
 *    cc.switchMode(CanvasMode.TILED);     // activates tile layer + tools
 *    cc.switchMode(CanvasMode.FREE_DRAW); // activates free-draw layer + tools
 *
 *  Thread-safety
 *  -------------
 *  Designed for single-threaded editor/rendering contexts. Not synchronized.
 *
 *  Rationale
 *  ---------
 *  Keeps canvas mode management simple and modular. By abstracting
 *  the active-layer swap into a single controller, higher-level
 *  systems can switch modes without duplicating scene graph logic.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corecanvas;

import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Minimal controller that swaps the active canvas layer (Tiled/FreeDraw)
 * into a known slot of the CoreSceneGraph2D. No rasterization yet.
 */
public final class CanvasController {

    public interface ToolSwitcher {
        void useTileTools();
        void useFreeDrawTools();
    }

    private final CoreSceneGraph2D scene;
    private final CanvasHost host;
    private final int canvasIndex;       // which index in the scene holds the canvas
    private final ToolSwitcher tools;

    public CanvasController(CoreSceneGraph2D scene,
                            CanvasHost host,
                            int canvasIndex,
                            ToolSwitcher tools) {
        if (scene == null) throw new IllegalArgumentException("scene == null");
        if (host == null) throw new IllegalArgumentException("host == null");
        if (canvasIndex < 0) throw new IllegalArgumentException("canvasIndex < 0");
        if (tools == null) throw new IllegalArgumentException("tools == null");
        this.scene = scene;
        this.host = host;
        this.canvasIndex = canvasIndex;
        this.tools = tools;
    }

    /** Ensure the scene currently contains the correct active layer at canvasIndex. */
    public void ensureActiveLayerInScene() {
        List<CoreLayerContract> layers = new ArrayList<>(scene.getLayers());
        if (canvasIndex >= layers.size()) return; // nothing to do yet (caller should have created layers)
        layers.set(canvasIndex, host.getActiveLayer());
        FrameworkUtils.setSceneGraphLayers(scene, layers);
    }

    public CanvasMode getMode() {
        return host.getMode();
    }

    /** Switch mode and replace the active layer in the scene graph. */
    public void switchMode(CanvasMode target) {
        if (target == null || target == host.getMode()) return;

        host.setMode(target);
        ensureActiveLayerInScene();

        if (target == CanvasMode.TILED) {
            tools.useTileTools();
        } else {
            tools.useFreeDrawTools();
        }
    }
}
