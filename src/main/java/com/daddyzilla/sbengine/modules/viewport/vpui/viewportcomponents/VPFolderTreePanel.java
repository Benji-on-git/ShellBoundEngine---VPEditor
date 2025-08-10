package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.tree.*;

import com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell.VPEditorFrame;

import java.awt.*;
import java.io.File;
import javax.swing.filechooser.FileSystemView;

public class VPFolderTreePanel extends JPanel {

    private final JTree fileTree;
    private final DefaultTreeModel treeModel;
    private final FileSystemView fileSystemView = FileSystemView.getFileSystemView();

    public VPFolderTreePanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(200, 600));

        // === Minimize button (top-right corner) ===
        JPanel header = new JPanel(new BorderLayout());
        JButton minimizeButton = new JButton("⏴");
        minimizeButton.setMargin(new Insets(2, 6, 2, 6));
        minimizeButton.addActionListener(_ -> triggerMinimize());
        header.add(minimizeButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // === File tree initialization ===
        File rootFile = new File(System.getProperty("user.dir"));
        DefaultMutableTreeNode rootNode = createFileNode(rootFile);
        treeModel = new DefaultTreeModel(rootNode);
        fileTree = new JTree(treeModel);
        fileTree.setRootVisible(true);
        fileTree.setShowsRootHandles(true);
        fileTree.setCellRenderer(new FileTreeCellRenderer());

        fileTree.addTreeWillExpandListener(new TreeWillExpandListener() {
            public void treeWillExpand(TreeExpansionEvent event) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) event.getPath().getLastPathComponent();
                loadChildNodes(node);
            }

            public void treeWillCollapse(TreeExpansionEvent event) {}
        });

        JScrollPane scrollPane = new JScrollPane(fileTree);
        add(scrollPane, BorderLayout.CENTER);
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

    private DefaultMutableTreeNode createFileNode(File file) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(file);
        if (file.isDirectory()) {
            node.add(new DefaultMutableTreeNode(true)); // Dummy node
        }
        return node;
    }

    private void loadChildNodes(DefaultMutableTreeNode parentNode) {
        Object userObject = parentNode.getUserObject();
        if (!(userObject instanceof File)) return;

        File parentFile = (File) userObject;
        File[] children = fileSystemView.getFiles(parentFile, true);

        parentNode.removeAllChildren();

        if (children != null) {
            for (File child : children) {
                if (child.isDirectory() || child.isFile()) {
                    parentNode.add(createFileNode(child));
                }
            }
        }

        treeModel.reload(parentNode);
    }

    // Renderer for nicer folder names and icons
    private static class FileTreeCellRenderer extends DefaultTreeCellRenderer {
        private final FileSystemView fsv = FileSystemView.getFileSystemView();

        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                      boolean sel, boolean expanded,
                                                      boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
            Object userObject = node.getUserObject();
            if (userObject instanceof File file) {
                setText(fsv.getSystemDisplayName(file));
                setIcon(fsv.getSystemIcon(file));
            }
            return this;
        }
    }
}
