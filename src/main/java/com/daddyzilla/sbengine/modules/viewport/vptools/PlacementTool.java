package com.daddyzilla.sbengine.modules.viewport.vptools;

import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.DefaultVPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.Renderer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayerManager;
import com.daddyzilla.sbengine.modules.viewport.vptilemap.TileLayer;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorTool;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBGraphics2D;

import java.awt.event.MouseEvent;
import java.util.function.Supplier;

public class PlacementTool implements EditorTool {

    /* ------------------------------------------------------------------ */
    /* FIELDS                                                             */
    /* ------------------------------------------------------------------ */
    private final int                 grid;                 // tile size in world units (pixels)
    private final VPLayerManager      layerMgr;
    private final Camera              cam;
    private final EditorToolManager   history;
    private final Supplier<Renderer>  rendererSupplier;     // keeps tool decoupled

    // last placed tile (tile-space coords)
    private int lastTx = Integer.MIN_VALUE;
    private int lastTy = Integer.MIN_VALUE;

    // most recent mouse event (for overlay)
    private MouseEvent currentMouseEvent = null;

    public PlacementTool(int gridSize,
                         VPLayerManager mgr,
                         Camera cam,
                         EditorToolManager toolMgr,
                         Supplier<Renderer> rendererSupplier) {
        this.grid     = gridSize;
        this.layerMgr = mgr;
        this.cam      = cam;
        this.history  = toolMgr;
        this.rendererSupplier = rendererSupplier != null ? rendererSupplier : () -> null;
    }

    /* ------------------------------------------------------------------ */
    /* TOOL META                                                          */
    /* ------------------------------------------------------------------ */
    @Override public String getName() { return "Placement"; }
    @Override public void activate()   { System.out.println("[Tool] Placement activated"); }
    @Override public void deactivate() { System.out.println("[Tool] Placement deactivated"); }

    /* ------------------------------------------------------------------ */
    /* OVERLAY PREVIEW (AWT-free)                                         */
    /* ------------------------------------------------------------------ */
    @Override
    public void renderOverlay(SBGraphics2D g) {
        if (currentMouseEvent == null) return;

        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        if (screenW <= 0 || screenH <= 0) return;

        // Mouse in screen space
        int mouseX = currentMouseEvent.getX();
        int mouseY = currentMouseEvent.getY();

        // screen -> world
        float cx = cam.getX();
        float cy = cam.getY();
        float zoom = cam.getZoom();

        float worldX = (mouseX - screenW * 0.5f) / zoom + cx;
        float worldY = (mouseY - screenH * 0.5f) / zoom + cy;

        // world -> tile
        int tx = (int) Math.floor(worldX / grid);
        int ty = (int) Math.floor(worldY / grid);

        // tile top-left -> screen for crisp preview
        int sx = Math.round((tx * (float) grid - cx) * zoom + screenW * 0.5f);
        int sy = Math.round((ty * (float) grid - cy) * zoom + screenH * 0.5f);
        int size = Math.max(1, Math.round(grid * zoom));

        // semi-transparent white preview
        g.setColor(0x64FFFFFF).fillRect(sx, sy, size, size);
    }

    /* ------------------------------------------------------------------ */
    /* HELPERS (AWT-free math)                                            */
    /* ------------------------------------------------------------------ */
    private int[] screenToTile(MouseEvent e) {
        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        float cx = cam.getX(), cy = cam.getY(), z = cam.getZoom();

        float worldX = (e.getX() - screenW * 0.5f) / z + cx;
        float worldY = (e.getY() - screenH * 0.5f) / z + cy;

        int tx = (int) Math.floor(worldX / grid);
        int ty = (int) Math.floor(worldY / grid);
        return new int[]{ tx, ty };
    }

    private TileLayer currentTileLayer() {
        VPLayer active = layerMgr.getActiveLayer();
        return (active instanceof DefaultVPLayer d) ? d.getTileLayer() : null;
    }

    private void markDirtyForTile(int tx, int ty) {
        Renderer r = rendererSupplier.get();
        if (!(r instanceof SB2DCanvas c)) return;

        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        float cx = cam.getX(), cy = cam.getY(), z = cam.getZoom();

        int sx = Math.round((tx * (float) grid - cx) * z + screenW * 0.5f);
        int sy = Math.round((ty * (float) grid - cy) * z + screenH * 0.5f);
        int size = Math.max(1, Math.round(grid * z));

        if (c.isDirtyRectanglesEnabled()) {
            c.markDirtyRegion(sx, sy, size, size);
        } else {
            c.markDirty();
        }
    }

    private void placeTile(TileLayer tl, int tx, int ty) {
        String prev = tl.getTile(tx, ty);
        tl.setTile(tx, ty, "grass");

        // record undo/redo and keep thumbnails updated
        history.pushCommand(new EditorToolManager.EditorCommand() {
            public void undo() {
                if (prev == null) tl.removeTile(tx, ty);
                else              tl.setTile(tx, ty, prev);
                markLayerDirtyAndRefreshThumb(tx, ty);
            }
            public void redo() {
                tl.setTile(tx, ty, "grass");
                markLayerDirtyAndRefreshThumb(tx, ty);
            }
            private void markLayerDirtyAndRefreshThumb(int xTile, int yTile) {
                if (layerMgr.getActiveLayer() instanceof DefaultVPLayer d) {
                    d.markThumbnailDirty();
                }
                markDirtyForTile(xTile, yTile);
            }
        });

        if (layerMgr.getActiveLayer() instanceof DefaultVPLayer d) {
            d.markThumbnailDirty();
        }
        markDirtyForTile(tx, ty);
    }

    /* ------------------------------------------------------------------ */
    /* MOUSE EVENTS                                                       */
    /* ------------------------------------------------------------------ */
    @Override
    public void onMousePressed(MouseEvent e) {
        TileLayer tl = currentTileLayer();
        if (tl == null) return;

        int[] t = screenToTile(e);
        int tx = t[0], ty = t[1];
        placeTile(tl, tx, ty);
        lastTx = tx; lastTy = ty;
        currentMouseEvent = e;
    }

    @Override
    public void onMouseDragged(MouseEvent e) {
        TileLayer tl = currentTileLayer();
        if (tl == null) return;

        int[] t = screenToTile(e);
        int tx = t[0], ty = t[1];
        if (tx != lastTx || ty != lastTy) {
            placeTile(tl, tx, ty);
            lastTx = tx; lastTy = ty;
        }
        currentMouseEvent = e;
    }

    @Override public void onMouseReleased(MouseEvent e) {
        lastTx = Integer.MIN_VALUE;
        lastTy = Integer.MIN_VALUE;
    }

    @Override public void onMouseMoved(MouseEvent e) {
        int[] t = screenToTile(e);
        lastTx = t[0]; lastTy = t[1];
        currentMouseEvent = e;
    }
}
