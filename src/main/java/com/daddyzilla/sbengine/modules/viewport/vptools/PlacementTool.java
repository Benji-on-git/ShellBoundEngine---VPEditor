package com.daddyzilla.sbengine.modules.viewport.vptools;

import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.DefaultVPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.RenderPass;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayerManager;
import com.daddyzilla.sbengine.modules.viewport.vptilemap.TileLayer;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorTool;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.sbinput.inputmanagers.InputManager;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.function.Supplier;

/**
 * Placement tool (AWT/Swing-free).
 * - Left-click places the current brush tile ("grass" placeholder)
 * - Drag places across multiple cells
 * - Shows a semi-transparent preview tile under the cursor
 *
 * Expects EditorToolManager to route inputmanager events.
 */
public final class PlacementTool implements EditorTool {

    /* ---------------------------- Config/refs ---------------------------- */
    private final int                grid;               // tile size in pixels
    private final VPLayerManager     layerMgr;
    private final Camera             cam;
    private final EditorToolManager  history;
    private final Supplier<RenderPass> rendererSupplier;   // for dirty rect updates

    /* ----------------------------- State -------------------------------- */
    private int lastTx = Integer.MIN_VALUE; // last placed tile (tile-space)
    private int lastTy = Integer.MIN_VALUE;

    // for overlay preview
    private int mouseX = -1;
    private int mouseY = -1;
    private boolean hasMouse = false;

    // simple brush name (until you plug in a palette)
    private String brushId = "grass";

    public PlacementTool(int gridSize,
                         VPLayerManager mgr,
                         Camera cam,
                         EditorToolManager toolMgr,
                         Supplier<RenderPass> rendererSupplier) {
        this.grid             = gridSize;
        this.layerMgr         = mgr;
        this.cam              = cam;
        this.history          = toolMgr;
        this.rendererSupplier = (rendererSupplier != null) ? rendererSupplier : () -> null;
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
        // (optional) swap brush with number keys later via input.is(inputmanager.KB.DIGIT1) etc.
    }

    /* ------------------------------ Mouse -------------------------------- */
    @Override
    public void onMousePressed(InputManager input) {
        updateMouseFromInput(input);

        final TileLayer tl = currentTileLayer();
        if (tl == null) return;

        final int[] t = screenToTile(mouseX, mouseY);
        final int tx = t[0], ty = t[1];

        placeTile(tl, tx, ty);
        lastTx = tx; lastTy = ty;
    }

    @Override
    public void onMouseDragged(InputManager input) {
        updateMouseFromInput(input);

        final TileLayer tl = currentTileLayer();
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

    private TileLayer currentTileLayer() {
        final VPLayer active = layerMgr.getActiveLayer();
        return (active instanceof DefaultVPLayer d) ? d.getTileLayer() : null;
    }

    private void placeTile(final TileLayer tl, final int tx, final int ty) {
        final String prev = tl.getTile(tx, ty);
        tl.setTile(tx, ty, brushId);

        history.pushCommand(new EditorToolManager.EditorCommand() {
            public void undo() {
                if (prev == null) tl.removeTile(tx, ty);
                else              tl.setTile(tx, ty, prev);
                afterChange(tx, ty);
            }
            public void redo() {
                tl.setTile(tx, ty, brushId);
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
        final VPLayer active = layerMgr.getActiveLayer();
        if (active instanceof DefaultVPLayer d) {
            d.markThumbnailDirty();
        }
    }

    private void markDirtyForTile(int tx, int ty) {
        final RenderPass r = rendererSupplier.get();
        if (!(r instanceof SB2DCanvas c)) return;

        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        final float cx = cam.getX(), cy = cam.getY(), z = cam.getZoom();

        final int sx = Math.round((tx * (float) grid - cx) * z + screenW * 0.5f);
        final int sy = Math.round((ty * (float) grid - cy) * z + screenH * 0.5f);
        final int size = Math.max(1, Math.round(grid * z));

        if (c.isDirtyRectanglesEnabled()) {
            c.markDirtyRegion(sx, sy, size, size);
        } else {
            c.markDirty();
        }
    }

    /* --------------------------- Optional API --------------------------- */
    public void setBrushId(String id) {
        if (id != null && !id.isEmpty()) this.brushId = id;
    }
    public String getBrushId() { return brushId; }
}
