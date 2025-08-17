package com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbswingcompat;

import javax.swing.*;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBPixelPresenter;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

/**
 * Presents SBRawImage to a window 1:1 in device pixels.
 * All AWT/Swing usage is contained here; the rest of the engine remains AWT-free.
 */
public final class SBHiDPIPresenter implements SBPixelPresenter {
    private JFrame frame;
    private JComponent canvas;
    private volatile SBRawImage lastFrame;

    private int logicalW, logicalH;
    private int scaleX = 1, scaleY = 1;

    // Back buffer to avoid realloc per present (TYPE_INT_ARGB matches SBRawImage format)
    private BufferedImage staging;

    @Override
    public void open(int logicalWidth, int logicalHeight, String title) {
        this.logicalW = Math.max(1, logicalWidth);
        this.logicalH = Math.max(1, logicalHeight);

        frame = new JFrame(title != null ? title : "SBEngine");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        canvas = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                presentInternal((Graphics2D) g);
            }
        };
        canvas.setPreferredSize(new Dimension(this.logicalW, this.logicalH));
        canvas.setBackground(new Color(0xFF2B2B2B, true));
        canvas.setOpaque(true);

        frame.setContentPane(canvas);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Track resize → update scale & logical size
        canvas.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                logicalW = Math.max(1, canvas.getWidth());
                logicalH = Math.max(1, canvas.getHeight());
                updateDeviceScale();
            }
        });

        updateDeviceScale();
    }

    @Override
    public void close() {
        if (frame != null) frame.dispose();
        frame = null; canvas = null; staging = null; lastFrame = null;
    }

    @Override
    public void resizeLogical(int logicalWidth, int logicalHeight) {
        this.logicalW = Math.max(1, logicalWidth);
        this.logicalH = Math.max(1, logicalHeight);
        if (canvas != null) {
            canvas.setPreferredSize(new Dimension(this.logicalW, this.logicalH));
            frame.pack();
            updateDeviceScale();
        }
    }

    @Override
    public void present(SBRawImage frameImg) {
        // Called by engine thread after SB2DCanvas.renderNow()
        lastFrame = frameImg;
        if (canvas != null) canvas.repaint();
    }

    @Override
    public int getDeviceScaleX() { return scaleX; }

    @Override
    public int getDeviceScaleY() { return scaleY; }

    @Override
    public int getLogicalWidth() { return logicalW; }

    @Override
    public int getLogicalHeight() { return logicalH; }

    // ===== Internals =====

    private void updateDeviceScale() {
        GraphicsConfiguration gc = (frame != null ? frame.getGraphicsConfiguration() : null);
        if (gc != null) {
            AffineTransform tx = gc.getDefaultTransform();
            scaleX = Math.max(1, (int)Math.round(tx.getScaleX()));
            scaleY = Math.max(1, (int)Math.round(tx.getScaleY()));
        } else {
            scaleX = scaleY = 1;
        }
        // staging will be (re)created lazily in paint if needed
    }

    private void presentInternal(Graphics2D g2) {
        final SBRawImage fb = lastFrame;
        if (fb == null) return;

        // 1) Reset to device pixel space (neutralize HiDPI transform)
        AffineTransform oldTx = g2.getTransform();
        g2.setTransform(new AffineTransform()); // identity in *device* pixels

        // 2) Enforce nearest + Src (no filtering / no darkening)
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setComposite(AlphaComposite.Src);

        // 3) Prepare a staging BufferedImage that exactly matches the framebuffer size
        int fbW = fb.getWidth(), fbH = fb.getHeight();
        if (staging == null || staging.getWidth() != fbW || staging.getHeight() != fbH) {
            staging = new BufferedImage(fbW, fbH, BufferedImage.TYPE_INT_ARGB);
        }
        int[] dst = ((DataBufferInt) staging.getRaster().getDataBuffer()).getData();
        System.arraycopy(fb.getPixels(), 0, dst, 0, dst.length);

        // 4) Draw 1:1 at (0,0) in device pixels (NO SCALING)
        g2.drawImage(staging, 0, 0, null);

        // 5) Restore transform if Swing UI draws after
        g2.setTransform(oldTx);
    }
}
