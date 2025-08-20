package com.daddyzilla.sbengine.modules.viewport.vptools;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorTool;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayer;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.lang.reflect.Method;
import java.util.function.Supplier;

/**
 * Placement tool (AWT/Swing-free).
 * - Left-click places the current brush tile ("grass" placeholder)
 * - Drag places across multiple cells
 * - Shows a semi-transparent preview tile under the cursor
 *
 * Expects EditorToolManager to route InputManager events.
 */
public final class PlacementTool implements EditorTool {

    /* ---------------------------- Config/refs ---------------------------- */
    private final int                         grid;               // tile size in pixels
    private final CoreLayerManager              layerMgr;
    private final CoreCameraContract                      cam;
    private final EditorToolManager           history;
    // Accept either RenderPass or SB2DCanvas; store generically
    private final Supplier<Object>            rendererSupplier;

    /* ----------------------------- State -------------------------------- */
    private int lastTx = Integer.MIN_VALUE; // last placed tile (tile-space)
    private int lastTy = Integer.MIN_VALUE;

    // for overlay preview
    private int mouseX = -1;
    private int mouseY = -1;
    private boolean hasMouse = false;

    // simple brush name (until you plug in a palette)
    private String brushId = "grass";

    // Overload so call sites can pass this::getRenderer when it returns SB2DCanvas
    public PlacementTool(int gridSize,
                         CoreLayerManager mgr,
                         CoreCameraContract cam,
                         EditorToolManager toolMgr,
                         Supplier<SB2DCanvas> rendererSupplier) {
        this.grid     = gridSize;
        this.layerMgr = mgr;
        this.cam      = cam;
        this.history  = toolMgr;
        this.rendererSupplier = (rendererSupplier != null) ? () -> rendererSupplier.get() : () -> null;
    }

    /* ----------------------------- Tool meta ---------------------------- */
    @Override public String getName()      { return "Placement"; }
    @Override public void activate()       { System.out.println("[Tool] Placement activated"); }
    @Override public void deactivate()     { System.out.println("[Tool] Placement deactivated"); }

    /* --------------------------- Overlay preview ------------------------ */
    @Override
    public void renderOverlay(SBGraphics2D g) {
        if (!hasMouse) return;

        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        if (screenW <= 0 || screenH <= 0) return;

        // screen -> world
        final float cx = cam.getX();
        final float cy = cam.getY();
        final float z  = cam.getZoom();

        final float worldX = (mouseX - screenW * 0.5f) / z + cx;
        final float worldY = (mouseY - screenH * 0.5f) / z + cy;

        // world -> tile
        final int tx = (int) Math.floor(worldX / grid);
        final int ty = (int) Math.floor(worldY / grid);

        // snap top-left of that tile back to screen (crisp)
        final int sx = Math.round((tx * (float) grid - cx) * z + screenW * 0.5f);
        final int sy = Math.round((ty * (float) grid - cy) * z + screenH * 0.5f);
        final int size = Math.max(1, Math.round(grid * z));

        // semi-transparent white preview
        g.setColor(0x64FFFFFF).fillRect(sx, sy, size, size);
    }

    /* ----------------------------- Keyboard ----------------------------- */
    @Override
    public void onKey(InputManager input) {
        // (optional) swap brush with number keys later via input.is(InputManager.KB.DIGIT1) etc.
    }

    /* ------------------------------ Mouse -------------------------------- */
    @Override
    public void onMousePressed(InputManager input) {
        updateMouseFromInput(input);

        final CoreTileLayer tl = currentTileLayer();
        if (tl == null) return;

        final int[] t = screenToTile(mouseX, mouseY);
        final int tx = t[0], ty = t[1];

        placeTile(tl, tx, ty);
        lastTx = tx; lastTy = ty;
    }

    @Override
    public void onMouseDragged(InputManager input) {
        updateMouseFromInput(input);

        final CoreTileLayer tl = currentTileLayer();
        if (tl == null) return;

        final int[] t = screenToTile(mouseX, mouseY);
        final int tx = t[0], ty = t[1];

        if (tx != lastTx || ty != lastTy) {
            placeTile(tl, tx, ty);
            lastTx = tx; lastTy = ty;
        }
    }

    @Override
    public void onMouseReleased(InputManager input) {
        updateMouseFromInput(input);
        lastTx = Integer.MIN_VALUE;
        lastTy = Integer.MIN_VALUE;
    }

    @Override
    public void onMouseMoved(InputManager input) {
        updateMouseFromInput(input);
        final int[] t = screenToTile(mouseX, mouseY);
        lastTx = t[0]; lastTy = t[1];
    }

    /* ----------------------------- Helpers ------------------------------ */
    private void updateMouseFromInput(InputManager input) {
        float mx = input.value(InputManager.MS.PosX);
        float my = input.value(InputManager.MS.PosY);
        if (!Float.isNaN(mx) && !Float.isNaN(my)) {
            mouseX = (int) mx;
            mouseY = (int) my;
            hasMouse = true;
        }
    }

    private int[] screenToTile(int sx, int sy) {
        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        final float cx = cam.getX(), cy = cam.getY(), z = cam.getZoom();

        final float worldX = (sx - screenW * 0.5f) / z + cx;
        final float worldY = (sy - screenH * 0.5f) / z + cy;

        final int tx = (int) Math.floor(worldX / grid);
        final int ty = (int) Math.floor(worldY / grid);
        return new int[]{ tx, ty };
    }

    private CoreTileLayer currentTileLayer() {
        final CoreLayerContract active = layerMgr.getActiveLayer();
        return (active instanceof CoreLayer d) ? d.getTileLayer() : null;
    }

    private void placeTile(final CoreTileLayer tl, final int tx, final int ty) {
        final String prev  = tl.getTile(tx, ty);
        final String newId = this.brushId; // snapshot brush at action time

        // No-op? Don't spam history.
        if ((prev == null && newId == null) || (prev != null && prev.equals(newId))) {
            return;
        }

        tl.setTile(tx, ty, newId);

        history.pushCommand(new EditorToolManager.EditorCommand() {
            @Override public void undo() {
                if (prev == null) tl.removeTile(tx, ty);
                else              tl.setTile(tx, ty, prev);
                afterChange(tx, ty);
            }
            @Override public void redo() {
                tl.setTile(tx, ty, newId);
                afterChange(tx, ty);
            }
            private void afterChange(int xTile, int yTile) {
                markActiveLayerThumbDirty();
                markDirtyForTile(xTile, yTile);
            }
        });

        markActiveLayerThumbDirty();
        markDirtyForTile(tx, ty);
    }

    private void markActiveLayerThumbDirty() {
        final CoreLayerContract active = layerMgr.getActiveLayer();
        if (active instanceof CoreLayer d) {
            d.markThumbnailDirty();
        }
    }

    /**
     * Try to use dirty-rect API if available; otherwise fall back to markDirty().
     * Works with either SB2DCanvas or any RenderPass that exposes these methods.
     */
    private void markDirtyForTile(int tx, int ty) {
        final Object canvas = rendererSupplier.get();
        if (canvas == null) return;

        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        final float cx = cam.getX(), cy = cam.getY(), z = cam.getZoom();

        final int sx = Math.round((tx * (float) grid - cx) * z + screenW * 0.5f);
        final int sy = Math.round((ty * (float) grid - cy) * z + screenH * 0.5f);
        final int size = Math.max(1, Math.round(grid * z));

        try {
            // Prefer markDirtyRegion if present
            Method mRegion = canvas.getClass().getMethod("markDirtyRegion", int.class, int.class, int.class, int.class);
            mRegion.invoke(canvas, sx, sy, size, size);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall through to markDirty()
        } catch (Exception ignored) { /* best-effort */ }

        try {
            Method m = canvas.getClass().getMethod("markDirty");
            m.invoke(canvas);
        } catch (Exception ignored) { /* best-effort */ }
    }

    /* --------------------------- Optional API --------------------------- */
    public void setBrushId(String id) {
        if (id != null && !id.isEmpty()) this.brushId = id;
    }
    public String getBrushId() { return brushId; }
}
