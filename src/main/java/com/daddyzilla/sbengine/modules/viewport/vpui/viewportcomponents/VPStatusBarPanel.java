package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;

import javax.swing.*;
import java.awt.*;

public class VPStatusBarPanel extends JPanel {
    
    @SuppressWarnings("unused")
    private final VPManager vpManager;
    private final JLabel statusLabel;

    public VPStatusBarPanel(VPManager vpManager) {
        this.vpManager = vpManager;
        this.statusLabel = new JLabel("Ready");

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(100, 25));
        setBackground(new Color(220, 220, 220));

        add(statusLabel, BorderLayout.WEST);
    }

    public void setStatus(String status) {
        statusLabel.setText(status);
    }
}
