package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell.VPEditorFrame;

import javax.swing.*;
import java.awt.*;

public class VPContextPanel extends JPanel {
    
    @SuppressWarnings("unused")
    private final VPManager vpManager;

    public VPContextPanel(VPManager vpManager) {
        this.vpManager = vpManager;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(200, 600));
        setBackground(new Color(240, 240, 240));

        // === Minimize Button (top-left corner) ===
        JPanel header = new JPanel(new BorderLayout());
        JButton minimizeButton = new JButton("⏵");
        minimizeButton.setMargin(new Insets(2, 6, 2, 6));
        minimizeButton.addActionListener(_ -> triggerMinimize());
        header.add(minimizeButton, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // === Placeholder label ===
        add(new JLabel("Context Panel (layers, props, anim)", SwingConstants.CENTER), BorderLayout.CENTER);
    }

    private void triggerMinimize() {
        Container parent = this.getParent();
        while (parent != null && !(parent instanceof VPEditorFrame)) {
            parent = parent.getParent();
        }
        if (parent instanceof VPEditorFrame) {
            setVisible(false);
        }
    }
}
