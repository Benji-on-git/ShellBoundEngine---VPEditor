package com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell;

import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcamera.CameraController;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBRawImage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;

public class VPViewportPanel extends JPanel {

    private final VPManager vpManager;
    private final CameraController cameraController;
    private final SB2DCanvas sbCanvas;

    public VPViewportPanel(VPManager vpManager) {
        this.vpManager = vpManager;
        this.cameraController = vpManager.getCameraController();

        setLayout(new BorderLayout());
        setDoubleBuffered(true);
        setFocusable(true);
        setRequestFocusEnabled(true);
        setFocusTraversalKeysEnabled(false);

        SB2DCanvas canvas = null;
        try {
            var r = vpManager.getRenderer();
            if (r instanceof SB2DCanvas c) {
                canvas = c;
            } else {
                System.err.println("[VPViewportPanel] Renderer is not SB2DCanvas; cannot embed directly.");
            }
        } catch (Throwable t) {
            System.err.println("[VPViewportPanel] Failed to access renderer: " + t);
        }
        this.sbCanvas = canvas;

        // Attach engine input
        addKeyListener(vpManager.getKeyboardInputHandler());
        var mouse = vpManager.getMouseInputHandler();
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);

        // Keep keyboard focus after clicks/drags
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) {
                if (!hasFocus()) requestFocusInWindow();
            }
        });

        // Grab focus when shown
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                requestFocusInWindow();
            }
        });

        // Simple repaint timer (~60 FPS)
        new Timer(16, _ -> repaint()).start();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        cameraController.updateViewportSize(getWidth(), getHeight());
        vpManager.onViewportResized(getWidth(), getHeight());
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (sbCanvas == null) {
            drawFallback(g0);
            return;
        }

        final int panelW = getWidth();
        final int panelH = getHeight();

        // If the canvas framebuffer doesn’t match the panel, resize it now
        SBRawImage frame = sbCanvas.getFrame();
        if (frame == null || frame.getWidth() != panelW || frame.getHeight() != panelH) {
            vpManager.onViewportResized(panelW, panelH); // this should call sbCanvas.resize(...)
            sbCanvas.renderNow();                        // render a fresh frame at the new size
            frame = sbCanvas.getFrame();
            if (frame == null) { drawFallback(g0); return; }
        }

        // Render if anything dirtied since last time
        if (sbCanvas.isDirty()) {
            sbCanvas.renderNow();
            frame = sbCanvas.getFrame();
            if (frame == null) { drawFallback(g0); return; }
        }

        // Convert to BufferedImage just for Swing paint
        Image img = frame.toBufferedImage();
        Graphics2D g = (Graphics2D) g0;

        // Prevent moiré: never filter the final blit
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // 1:1 draw – no scaling, no borders (since sizes match now)
        g.drawImage(img, 0, 0, null);
    }


        private void drawFallback(Graphics g) {
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(30, 30, 30));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(200, 200, 200, 180));
            g.drawString("Viewport unavailable", 12, 20);
        }
    }
