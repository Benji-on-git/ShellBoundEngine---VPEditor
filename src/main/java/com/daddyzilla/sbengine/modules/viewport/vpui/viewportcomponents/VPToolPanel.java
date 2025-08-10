package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;

import javax.swing.*;
import java.awt.*;

public class VPToolPanel extends JPanel {
   
    @SuppressWarnings("unused")
    private final EditorToolManager toolManager;

    public VPToolPanel(EditorToolManager toolManager) {
        this.toolManager = toolManager;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(180, 200));
        setBackground(new Color(230, 230, 230));

        add(new JLabel("Tools"));
        add(makeToolButton("Placement", () -> toolManager.activate("Placement")));
        add(makeToolButton("Selection", () -> toolManager.activate("Selection")));
        add(makeToolButton("Deletion", () -> toolManager.activate("Deletion")));
    }

    private JButton makeToolButton(String name, Runnable action) {
        JButton button = new JButton(name);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(_ -> action.run());
        return button;
    }
}
