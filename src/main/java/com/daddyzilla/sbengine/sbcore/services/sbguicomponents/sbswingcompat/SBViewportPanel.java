package com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbswingcompat;

import javax.swing.*;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.function.Consumer;

/**
 * Engine-owned viewport surface that implements SBViewportSurface.
 * Swing is used only inside the private Bridge component to present pixels.
 */
public final class SBViewportPanel implements SBCanvasSurface {

    // ===== Engine-facing state =====
    private volatile SBRawImage frame;   // last device-pixel frame
    private volatile int logicalW;       // logical size (Swing layout)
    private volatile int logicalH;
    private volatile int scaleX = 1;     // device scale (from Bridge GC)
    private volatile int scaleY = 1;
    private volatile int bgARGB = 0xFF2B2B2B;

    private Consumer<SBCanvasSurface> resizeListener;

    // Swing bridge (hidden from engine)
    private final Bridge bridge = new Bridge();

    public SBViewportPanel(int initialLogicalW, int initialLogicalH) {
        this.logicalW = Math.max(1, initialLogicalW);
        this.logicalH = Math.max(1, initialLogicalH);
        bridge.setPreferredSize(new Dimension(this.logicalW, this.logicalH));
    }

    /* ================= SBViewportSurface ================= */

    @Override
    public void present(SBRawImage frame) {
        this.frame = frame;
        bridge.repaintIfShowing();
    }

    @Override public int getLogicalWidth()  { return logicalW; }
    @Override public int getLogicalHeight() { return logicalH; }
    @Override public int getDeviceScaleX()  { return Math.max(1, scaleX); }
    @Override public int getDeviceScaleY()  { return Math.max(1, scaleY); }

    @Override
    public void onResize(Consumer<SBCanvasSurface> listener) {
        this.resizeListener = listener;
    }

    @Override
    public void setBackgroundARGB(int argb) {
        this.bgARGB = argb;
        bridge.setBackground(new Color(bgARGB, true));
        bridge.repaintIfShowing();
    }

    @Override
    public void open(int logicalWidth, int logicalHeight, String title) {
        this.logicalW = Math.max(1, logicalWidth);
        this.logicalH = Math.max(1, logicalHeight);
        bridge.setPreferredSize(new Dimension(this.logicalW, this.logicalH));
    }

    @Override
    public void close() {
        // no-op for embedded Swing; if you wrap this in a window, dispose there
    }

    /** Device-pixel framebuffer size you should render at. */
    public Dimension getDeviceFramebufferSize() {
        return new Dimension(
            Math.max(1, logicalW * getDeviceScaleX()),
            Math.max(1, logicalH * getDeviceScaleY())
        );
    }

    /** Editor shell can add this to Swing layouts (kept for transitional UI). */
    public JComponent getSwingComponent() { return bridge; }

    /* ================= Swing bridge (internal) ================= */

    private final class Bridge extends JComponent {
        private BufferedImage staging; // TYPE_INT_ARGB

        Bridge() {
            setOpaque(true);
            setBackground(new Color(bgARGB, true));
            setDoubleBuffered(false);

            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override public void componentResized(java.awt.event.ComponentEvent e) {
                    logicalW = Math.max(1, getWidth());
                    logicalH = Math.max(1, getHeight());
                    updateScaleFromGC();
                    if (resizeListener != null) resizeListener.accept(SBViewportPanel.this);
                }
            });
        }

        void repaintIfShowing() { if (isShowing()) repaint(); }

        private void updateScaleFromGC() {
            GraphicsConfiguration gc = getGraphicsConfiguration();
            if (gc != null) {
                AffineTransform tx = gc.getDefaultTransform();
                scaleX = Math.max(1, (int)Math.round(tx.getScaleX()));
                scaleY = Math.max(1, (int)Math.round(tx.getScaleY()));
            } else {
                scaleX = scaleY = 1;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            final SBRawImage fb = frame;

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                // Enter device-pixel space (neutralize HiDPI transform)
                AffineTransform old = g2.getTransform();
                g2.setTransform(new AffineTransform());

                // Clear in device pixels
                g2.setComposite(AlphaComposite.Src);
                g2.setColor(new Color(bgARGB, true));
                g2.fillRect(0, 0,
                        getWidth()  * Math.max(1, scaleX),
                        getHeight() * Math.max(1, scaleY));

                if (fb != null) {
                    // Nearest + Src; draw 1:1 at (0,0)
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                    g2.setComposite(AlphaComposite.Src);

                    int w = fb.getWidth(), h = fb.getHeight();
                    if (staging == null || staging.getWidth() != w || staging.getHeight() != h) {
                        staging = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                    }
                    int[] dst = ((DataBufferInt) staging.getRaster().getDataBuffer()).getData();
                    System.arraycopy(fb.getPixels(), 0, dst, 0, dst.length);

                    g2.drawImage(staging, 0, 0, null);
                }

                g2.setTransform(old);
            } finally {
                g2.dispose();
            }
        }
    }
}
