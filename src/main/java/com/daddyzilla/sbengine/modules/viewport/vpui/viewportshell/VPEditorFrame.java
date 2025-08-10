package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPContextPanel;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPFolderTreePanel;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPToolPanel;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.LayersPanel.VPLayerPanel;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents.VPViewportButtons;

import javax.swing.*;
import java.awt.*;

/**
 * Swing frame that hosts the viewport and editor UI.
 */
public class VPEditorFrame extends JFrame {

    @SuppressWarnings("unused")
    private final VPManager vp;
    private final JDesktopPane desktop = new JDesktopPane();
    private final VPViewportPanel viewportPanel; // <-- Background viewport layer

    public VPEditorFrame(VPManager vp) {
        this.vp = vp;

        setTitle("SBEngine Viewport Editor");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        /* ----- viewport canvas (z-order 0) --------------------------- */
        this.viewportPanel = new VPViewportPanel(vp);
        viewportPanel.setBounds(0, 0, 1920, 1080);
        desktop.add(viewportPanel, Integer.valueOf(0));

        /* ----- floating palettes (z-order 1) ------------------------- */
        desktop.add(palette("Files",  new VPFolderTreePanel(),              20, 300, 250, 400), 1);
        desktop.add(palette("Tools",  new VPToolPanel(vp.getToolManager()), 20,  20, 180, 250), 1);
        desktop.add(palette("Context",new VPContextPanel(vp),             1600,  20, 250, 300), 1);
        desktop.add(new VPLayerPanel(vp), Integer.valueOf(1));

        /* ----- top-right viewport toolbar --------------------------- */
        JToolBar toolbar = new VPViewportButtons(vp).build();
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel northRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        northRight.setOpaque(false);
        northRight.add(toolbar);

        add(northRight, BorderLayout.NORTH);

        /* ----- desktop layer                                         */
        add(desktop, BorderLayout.CENTER);
        setVisible(true);

        SwingUtilities.invokeLater(vp::centerCameraOnOrigin);
    }

    public VPViewportPanel getViewportPanel() {
        return this.viewportPanel;
    }

    private JInternalFrame palette(String title, JComponent body, int x, int y, int w, int h) {
        JInternalFrame f = new JInternalFrame(title, true, true, true, true);
        f.setLayout(new BorderLayout());
        f.add(body, BorderLayout.CENTER);
        f.setBounds(x, y, w, h);
        f.setVisible(true);
        f.putClientProperty("JInternalFrame.isPalette", Boolean.TRUE);
        return f;
    }
}
