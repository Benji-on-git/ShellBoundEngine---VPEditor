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
