package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.LayersPanel;

import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.DefaultVPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayerManager;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.panelmangers.VPThumbnailManager;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBRawImage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

/**
 * Swing layer list panel wired to the AWT-free rendering stack.
 * Uses VPThumbnailService (SBRawImage) and converts to ImageIcon at the UI boundary.
 */
public class VPLayerPanel extends JInternalFrame {

    private static final int THUMB_PX = 48;

    private final VPManager      vpManager;
    private final VPLayerManager layerManager;
    private final JPanel         listPanel;
    private final List<JPanel>   layerRows = new ArrayList<>();

    private final VPThumbnailManager thumbService;
    private final Map<VPLayer, JLabel> thumbLabels = new HashMap<>();

    public VPLayerPanel(VPManager vpManager) {
        super("Layers", true, true, true, true);
        this.vpManager    = vpManager;
        this.layerManager = vpManager.getLayerManager();

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        setContentPane(new JScrollPane(listPanel));
        setSize(240, 520);
        setVisible(true);

        Camera thumbCam = new Camera();
        thumbCam.setViewportSize(THUMB_PX, THUMB_PX);
        thumbCam.setZoom(1.0f);
        thumbCam.setPosition(0f, 0f);

        SB2DCanvas canvas = null;
        if (vpManager.getRenderer() instanceof SB2DCanvas c) {
            canvas = c;
        } else {
            System.err.println("[VPLayerPanel] Renderer is not SB2DCanvas; thumbnails may be disabled.");
        }

        thumbService = new VPThumbnailManager(Objects.requireNonNull(canvas, "SB2DCanvas required for thumbnails"),
                                              thumbCam, THUMB_PX);
        thumbService.setListener((layer, raw) -> {
            JLabel label = thumbLabels.get(layer);
            if (label != null && raw != null) {
                ImageIcon icon = new ImageIcon(raw.toBufferedImage());
                SwingUtilities.invokeLater(() -> label.setIcon(icon));
            }
        });

        refresh();
    }

    public void refresh() {
        listPanel.removeAll();
        layerRows.clear();
        thumbLabels.clear();

        // Only show non-system layers
        List<VPLayer> layers = layerManager.getUserLayers();
        for (int i = layers.size() - 1; i >= 0; i--) {
            VPLayer l = layers.get(i);
            JPanel row = createLayerRow(l);
            layerRows.add(row);
            listPanel.add(row);

            thumbService.request(l);
            if (thumbService.getCached(l) == null) {
                thumbService.refreshNow(l);
            }
        }

        JButton add = new JButton("+ New Layer");
        add.setAlignmentX(Component.CENTER_ALIGNMENT);
        add.addActionListener(_ -> createNewLayer());
        listPanel.add(Box.createVerticalStrut(10));
        listPanel.add(add);

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createLayerRow(VPLayer layer) {
        JPanel row = new JPanel(new BorderLayout());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        row.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JLabel thumb = new JLabel();
        thumb.setPreferredSize(new Dimension(THUMB_PX, THUMB_PX));
        thumb.setHorizontalAlignment(SwingConstants.CENTER);
        thumb.setVerticalAlignment(SwingConstants.CENTER);
        SBRawImage cached = thumbService.getCached(layer);
        if (cached != null) {
            thumb.setIcon(new ImageIcon(cached.toBufferedImage()));
        } else {
            thumb.setIcon(makePlaceholderIcon(THUMB_PX, THUMB_PX));
        }
        thumbLabels.put(layer, thumb);
        row.add(thumb, BorderLayout.WEST);

        JLabel name = new JLabel(layer.getName());
        name.setOpaque(true);
        name.setBackground(layerManager.getActiveLayer() == layer ? Color.LIGHT_GRAY : Color.WHITE);
        name.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        MouseAdapter popupListener = buildPopupFor(layer);
        name.addMouseListener(popupListener);
        row.addMouseListener(popupListener);

        name.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                    layerManager.setActiveLayer(layer.getName());
                    refresh();
                }
            }
        });

        JCheckBox vis = new JCheckBox();
        vis.setSelected(layer.isVisible());
        vis.addActionListener(_ -> {
            layer.setVisible(vis.isSelected());
            if (layer instanceof DefaultVPLayer d) d.markThumbnailDirty();
            thumbService.request(layer);
            refresh();
        });

        JPanel center = new JPanel(new BorderLayout());
        center.add(name, BorderLayout.CENTER);
        center.add(vis , BorderLayout.EAST);
        row.add(center, BorderLayout.CENTER);

        JButton up   = new JButton("↑");
        JButton down = new JButton("↓");
        up.setMargin(new Insets(1, 4, 1, 4));
        down.setMargin(new Insets(1, 4, 1, 4));
        up.addActionListener(_ -> { layerManager.moveLayerUp(layer);   reorder(); });
        down.addActionListener(_ -> { layerManager.moveLayerDown(layer); reorder(); });

        JPanel right = new JPanel(new GridLayout(2, 1));
        right.add(up); right.add(down);
        row.add(right, BorderLayout.EAST);

        return row;
    }

    private MouseAdapter buildPopupFor(VPLayer layer){
        JPopupMenu menu = new JPopupMenu();

        JMenuItem rename = new JMenuItem("Rename Layer…");
        rename.addActionListener(_ -> {
            String newName = JOptionPane.showInputDialog(this, "Layer name:", layer.getName());
            if (newName != null && !newName.trim().isEmpty()) {
                layerManager.renameLayer(layer.getName(), newName.trim());
                refresh();
            }
        });
        menu.add(rename);

        JMenuItem del = new JMenuItem("Delete Layer");
        del.addActionListener(_ -> {
            int yes = JOptionPane.showConfirmDialog(this,
                    "Delete \"" + layer.getName() + "\" ?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (yes == JOptionPane.YES_OPTION){
                layerManager.deleteLayer(layer);
                vpManager.getSceneGraph().removeLayer(layer);
                refresh();
            }
        });
        menu.add(del);

        JMenuItem alpha = new JMenuItem("Add Alpha Layer");
        alpha.addActionListener(_ -> {
            String nm = JOptionPane.showInputDialog(this,
                    "Alpha layer name:", layer.getName() + "_alpha");
            if (nm != null && !nm.trim().isEmpty()){
                VPLayer newL = layerManager.addAlphaLayerAbove(layer, nm.trim());
                vpManager.getSceneGraph().addLayer(newL);
                refresh();
            }
        });
        menu.add(alpha);
        menu.addSeparator();

        JMenuItem mergeDown = new JMenuItem("Merge Down");
        mergeDown.addActionListener(_ -> {
            layerManager.mergeDown(layer);
            reorder();
        });
        menu.add(mergeDown);

        JMenuItem mergeVis = new JMenuItem("Merge Visible Layers");
        mergeVis.addActionListener(_ -> {
            layerManager.mergeVisible();
            reorder();
        });
        menu.add(mergeVis);
        menu.addSeparator();

        JMenuItem undo = new JMenuItem("Undo");
        undo.addActionListener(_ -> vpManager.getToolManager().undo());
        JMenuItem redo = new JMenuItem("Redo");
        redo.addActionListener(_ -> vpManager.getToolManager().redo());
        menu.add(undo); menu.add(redo);

        return new MouseAdapter(){
            public void mousePressed (MouseEvent e){ maybe(e); }
            public void mouseReleased(MouseEvent e){ maybe(e); }
            private void maybe(MouseEvent e){
                if (e.isPopupTrigger()){
                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        };
    }

    private void createNewLayer(){
        String name = JOptionPane.showInputDialog(this,"Enter layer name:",
                                                  "New Layer",
                                                  JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        DefaultVPLayer nl = layerManager.createLayer(name.trim());
        vpManager.getSceneGraph().addLayer(nl);
        layerManager.setActiveLayer(nl.getName());
        refresh();
    }

    private void reorder(){
        vpManager.getSceneGraph().setLayers(layerManager.getRenderOrder());
        refresh();
    }

    private static ImageIcon makePlaceholderIcon(int w, int h) {
        SBRawImage raw = new SBRawImage(w, h);
        int border = 0xFF464646;
        int fill   = 0xFF282828;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                raw.setPixel(x, y, (x==0||y==0||x==w-1||y==h-1) ? border : fill);
            }
        }
        return new ImageIcon(raw.toBufferedImage());
    }
}