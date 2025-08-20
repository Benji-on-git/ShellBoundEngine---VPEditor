package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.layers;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.panelmanagers.VPThumbnailManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayer;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SB2DCanvas;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.color.SBColor;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import static com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImageAccess.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Headless, SBEngine-drawn layer panel (no Swing/AWT).
 * Renders into an SBRawImage and accepts mouse events.
 * Host (RIG) implements PanelListener for text and dialogs.
 */
public final class VPLayerPanel {

    // --- layout config ---
    private static final int ROW_H  = 64;
    private static final int PAD    = 6;
    private static final int THUMB  = 48;
    private static final int BTN_W  = 22;
    private static final int BTN_H  = 20;
    private static final int GAP    = 8;

    // --- colors (SBColor = single source of truth) ---
    private static final SBColor COL_BG        = SBColor.argb(0xFF202020);
    private static final SBColor COL_PANEL_BG  = SBColor.argb(0xFF262626);
    private static final SBColor COL_BORDER    = SBColor.argb(0xFF444444);
    private static final SBColor COL_TEXT      = SBColor.argb(0xFFEFEFEF);
    private static final SBColor COL_TEXT_DIM  = SBColor.argb(0xFFB0B0B0);
    private static final SBColor COL_ACTIVE    = SBColor.argb(0xFF333842);
    private static final SBColor COL_BTN       = SBColor.argb(0xFF3A3A3A);
    private static final SBColor COL_BTN_HOT   = SBColor.argb(0xFF4A4A4A);
    private static final SBColor COL_CHECK_BG  = SBColor.argb(0xFF2A2A2A);
    private static final SBColor COL_CHECK_ON  = SBColor.argb(0xFF54D972);
    private static final SBColor COL_PH_BORDER = SBColor.argb(0xFF464646);
    private static final SBColor COL_PH_FILL   = SBColor.argb(0xFF282828);

    // --- deps/state ---
    private final VPManager vpManager;
    private final CoreLayerManager layerManager;
    private final VPThumbnailManager thumbService;

    private final Map<CoreLayerContract, SBRawImage> thumbCache = new HashMap<>();

    private final PanelListener listener;

    private int width, height;
    private int scrollY;
    private boolean dirty = true;

    private int hoverRow = -1;
    private HoverPart hoverPart = HoverPart.NONE;

    public interface PanelListener {
        // RIG-side text rendering (since SBGraphics2D is shape-based)
        void drawText(SBRawImage dst, int x, int y, String text, int argb);
        // RIG-side dialogs
        String prompt(String title, String initial);
        boolean confirm(String message);
        // RIG should repaint when needed
        void requestRepaint();
    }

    private enum HoverPart { NONE, THUMB, NAME, VIS, BTN_UP, BTN_DN }

    public VPLayerPanel(VPManager vpManager, int width, int height, PanelListener listener) {
        this.vpManager = vpManager;
        this.layerManager = vpManager.getLayerManager();
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.listener = listener;

        // Thumbnail camera/service
        Camera cam = new Camera();
        cam.setViewportSize(THUMB, THUMB);
        cam.setZoom(1.0f);
        cam.setPosition(0f, 0f);

        SB2DCanvas canvas = (vpManager.getRenderer() instanceof SB2DCanvas)
                ? (SB2DCanvas) vpManager.getRenderer()
                : null;
        if (canvas == null) throw new IllegalStateException("SB2DCanvas renderer required for thumbnails.");

        this.thumbService = new VPThumbnailManager(canvas, cam, THUMB);
        this.thumbService.setListener((layer, raw) -> {
            if (raw != null) thumbCache.put(layer, raw);
            markDirty();
        });

        requestAllThumbnails();
    }

    // --- public API --------------------------------------------------------------

    public void setSize(int w, int h) {
        if (w != this.width || h != this.height) {
            this.width = Math.max(1, w);
            this.height = Math.max(1, h);
            markDirty();
        }
    }

    /** Draw the panel into dst. Call each frame or when {@link #isDirty()} becomes true. */
    public void draw(SBRawImage dst) {
        // keep internal size aligned with target
        int W = width(dst), H = height(dst);
        if (W != this.width || H != this.height) {
            this.width = W; this.height = H;
        }

        SBGraphics2D g = new SBGraphics2D(dst);
        g.setColor(COL_PANEL_BG.argb()).fillRect(0, 0, width, height);

        List<CoreLayerContract> layers = layerManager.getUserLayers(); // bottom->top
        int n = layers.size();

        int yCursor = -scrollY + PAD;

        // Draw top-most first for correct visual stacking
        for (int i = n - 1, display = 0; i >= 0; i--, display++) {
            CoreLayerContract layer = layers.get(i);
            boolean isActive = (layerManager.getActiveLayer() == layer);

            int rowY = yCursor;
            int rowH = ROW_H;
            int rowX = PAD;
            int rowW = width - PAD * 2;

            // Cull off-screen rows
            if (rowY > height || rowY + rowH < 0) {
                yCursor += rowH + 1;
                continue;
            }

            // row bg + border
            g.setColor((isActive ? COL_ACTIVE : COL_BG).argb()).fillRect(rowX, rowY, rowW, rowH);
            g.setColor(COL_BORDER.argb()).drawRect(rowX, rowY, rowW, rowH);

            // thumbnail
            int thX = rowX + PAD;
            int thY = rowY + (rowH - THUMB) / 2;
            SBRawImage thumb = thumbCache.get(layer);
            if (thumb == null) thumb = makePlaceholderRaw(THUMB, THUMB);
            blit(thumb, dst, thX, thY);

            // visibility box (right)
            int visW = BTN_W, visH = BTN_H;
            int visX = rowX + rowW - PAD - visW;
            int visY = rowY + (rowH - visH) / 2;
            g.setColor(COL_CHECK_BG.argb()).fillRect(visX, visY, visW, visH);
            g.setColor(COL_BORDER.argb()).drawRect(visX, visY, visW, visH);
            if (layer.isVisible()) {
                g.setColor(COL_CHECK_ON.argb());
                g.drawLine(visX + 4, visY + visH/2, visX + visW/2, visY + visH - 4);
                g.drawLine(visX + visW/2, visY + visH - 4, visX + visW - 4, visY + 4);
            }

            // up/down buttons
            int btnDnX = visX - GAP - BTN_W;
            int btnUpX = btnDnX - GAP - BTN_W;
            int btnY   = visY;

            int upBg = (hoverRow == display && hoverPart == HoverPart.BTN_UP) ? COL_BTN_HOT.argb() : COL_BTN.argb();
            int dnBg = (hoverRow == display && hoverPart == HoverPart.BTN_DN) ? COL_BTN_HOT.argb() : COL_BTN.argb();

            g.setColor(upBg).fillRect(btnUpX, btnY, BTN_W, BTN_H);
            g.setColor(COL_BORDER.argb()).drawRect(btnUpX, btnY, BTN_W, BTN_H);
            g.drawLine(btnUpX + BTN_W/2, btnY + 4,         btnUpX + 4,          btnY + BTN_H - 4);
            g.drawLine(btnUpX + BTN_W/2, btnY + 4,         btnUpX + BTN_W - 4,  btnY + BTN_H - 4);

            g.setColor(dnBg).fillRect(btnDnX, btnY, BTN_W, BTN_H);
            g.setColor(COL_BORDER.argb()).drawRect(btnDnX, btnY, BTN_W, BTN_H);
            g.drawLine(btnDnX + 4,        btnY + 4,        btnDnX + BTN_W/2,    btnY + BTN_H - 4);
            g.drawLine(btnDnX + BTN_W - 4,btnY + 4,        btnDnX + BTN_W/2,    btnY + BTN_H - 4);

            // name (host text renderer)
            int nameX = thX + THUMB + GAP;
            int nameY = rowY + ROW_H / 2;
            String name = layer.getName();
            if (listener != null) {
                listener.drawText(dst, nameX, nameY, name,
                        (isActive ? COL_TEXT : COL_TEXT_DIM).argb());
            }

            yCursor += rowH + 1;
        }

        dirty = false;
    }

    public void onMouseMove(int x, int y) {
        int idx = rowIndexAtY(y);
        HoverPart part = hitTestPart(x, y, idx);
        if (idx != hoverRow || part != hoverPart) {
            hoverRow = idx;
            hoverPart = part;
            markDirty();
        }
    }

    public void onMouseLeave() {
        hoverRow = -1;
        hoverPart = HoverPart.NONE;
        markDirty();
    }

    /** positive deltaY scrolls down content */
    public void onMouseScroll(int deltaY) {
        int maxScroll = Math.max(0, listHeight() - height + PAD * 2);
        int ny = scrollY + deltaY;
        if (ny < 0) ny = 0;
        if (ny > maxScroll) ny = maxScroll;
        if (ny != scrollY) { scrollY = ny; markDirty(); }
    }

    /** button: 0=left, 1=right, 2=middle (host convention) */
    public void onMouseDown(int x, int y, int button) {
        int displayIdx = rowIndexAtY(y);
        if (displayIdx < 0) return;

        List<CoreLayerContract> layers = layerManager.getUserLayers();
        int n = layers.size();
        int modelIdx = (n - 1) - displayIdx; // invert top-first display to bottom-first model
        if (modelIdx < 0 || modelIdx >= n) return;

        CoreLayerContract layer = layers.get(modelIdx);
        HoverPart part = hitTestPart(x, y, displayIdx);

        if (button == 0) {
            switch (part) {
                case NAME, THUMB -> {
                    layerManager.setActiveLayer(layer.getName());
                    markDirty();
                }
                case VIS -> {
                    layer.setVisible(!layer.isVisible());
                    if (layer instanceof CoreLayer d) d.markThumbnailDirty();
                    thumbService.request(layer);
                    markDirty();
                }
                case BTN_UP -> {
                    layerManager.moveLayerUp(layer);
                    reorder();
                }
                case BTN_DN -> {
                    layerManager.moveLayerDown(layer);
                    reorder();
                }
                default -> {}
            }
        } else if (button == 1) {
            // simple headless context actions via listener prompts
            contextMenuActions(layer);
        }
    }

    /** Call when layers were added/removed/renamed externally. */
    public void refreshData() {
        requestAllThumbnails();
        markDirty();
    }

    public boolean isDirty() { return dirty; }

    // --- internals ---------------------------------------------------------------

    private void requestAllThumbnails() {
        for (CoreLayerContract l : layerManager.getUserLayers()) {
            SBRawImage c = thumbService.getCached(l);
            if (c != null) thumbCache.put(l, c);
            thumbService.request(l);
        }
    }

    private void reorder() {
        vpManager.getSceneGraph().setLayers(layerManager.getRenderOrder());
        requestAllThumbnails();
        markDirty();
    }

    private void markDirty() {
        dirty = true;
        if (listener != null) listener.requestRepaint();
    }

    private int listHeight() {
        int rows = layerManager.getUserLayers().size();
        return PAD + rows * (ROW_H + 1) + PAD;
    }

    private int rowIndexAtY(int y) {
        int yy = y + scrollY - PAD;
        if (yy < 0) return -1;
        int idx = yy / (ROW_H + 1);
        int rows = layerManager.getUserLayers().size();
        return (idx >= 0 && idx < rows) ? idx : -1;
    }

    private HoverPart hitTestPart(int x, int y, int displayIdx) {
        if (displayIdx < 0) return HoverPart.NONE;

        int rowY = PAD + displayIdx * (ROW_H + 1) - scrollY;
        int rowX = PAD;
        int rowW = width - PAD * 2;
        if (y < rowY || y >= rowY + ROW_H) return HoverPart.NONE;

        int thX = rowX + PAD;
        int thY = rowY + (ROW_H - THUMB) / 2;
        if (x >= thX && x < thX + THUMB && y >= thY && y < thY + THUMB) return HoverPart.THUMB;

        int visX = rowX + rowW - PAD - BTN_W;
        int visY = rowY + (ROW_H - BTN_H) / 2;
        if (x >= visX && x < visX + BTN_W && y >= visY && y < visY + BTN_H) return HoverPart.VIS;

        int btnDnX = visX - GAP - BTN_W;
        int btnUpX = btnDnX - GAP - BTN_W;
        int btnY   = visY;

        if (x >= btnUpX && x < btnUpX + BTN_W && y >= btnY && y < btnY + BTN_H) return HoverPart.BTN_UP;
        if (x >= btnDnX && x < btnDnX + BTN_W && y >= btnY && y < btnY + BTN_H) return HoverPart.BTN_DN;

        return HoverPart.NAME;
    }

    private static SBRawImage makePlaceholderRaw(int w, int h) {
        SBRawImage raw = new SBRawImage(w, h);
        for (int yy = 0; yy < h; yy++) {
            for (int xx = 0; xx < w; xx++) {
                boolean b = (xx == 0 || yy == 0 || xx == w - 1 || yy == h - 1);
                raw.setPixel(xx, yy, (b ? COL_PH_BORDER : COL_PH_FILL).argb());
            }
        }
        return raw;
    }

    // Right-click context actions (rename/delete/alpha/merge/undo/redo)
    private void contextMenuActions(CoreLayerContract layer) {
        if (listener == null || layer == null) return;

        String choice = listener.prompt(
                "Action (rename/delete/alpha/mergeDown/mergeVis/undo/redo):", "");
        if (choice == null) return;

        switch (choice.trim().toLowerCase()) {
            case "rename" -> {
                String newName = listener.prompt("Layer name:", layer.getName());
                if (newName != null && !newName.trim().isEmpty()) {
                    layerManager.renameLayer(layer.getName(), newName.trim());
                    requestAllThumbnails();
                    markDirty();
                }
            }
            case "delete" -> {
                if (listener.confirm("Delete \"" + layer.getName() + "\" ?")) {
                    layerManager.deleteLayer(layer);
                    vpManager.getSceneGraph().removeLayer(layer);
                    requestAllThumbnails();
                    markDirty();
                }
            }
            case "alpha" -> {
                String nm = listener.prompt(
                        "Alpha layer name:", layer.getName() + "_alpha");
                if (nm != null && !nm.trim().isEmpty()) {
                    CoreLayerContract newL = layerManager.addAlphaLayerAbove(layer, nm.trim());
                    vpManager.getSceneGraph().addLayer(newL);
                    requestAllThumbnails();
                    markDirty();
                }
            }
            case "mergedown" -> {
                layerManager.mergeDown(layer);
                reorder();
            }
            case "mergevis" -> {
                layerManager.mergeVisible();
                reorder();
            }
            case "undo" -> {
                vpManager.getToolManager().undo();
                requestAllThumbnails();
                markDirty();
            }
            case "redo" -> {
                vpManager.getToolManager().redo();
                requestAllThumbnails();
                markDirty();
            }
            default -> {
                // no-op
            }
        }
    }
}
