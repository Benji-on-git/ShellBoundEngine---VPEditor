/**
 * ======================================================
 * 
 *                ViewPortBridge
 * 
 *========================================================
 * Bridge utilities for embedding an SBEngine viewport surface (`SBCanvasSurface`)
 * into a host application’s UI layer.
 *
 * This version provides desktop bindings (currently Swing-compatible) to:
 * - create and mount a window or container
 * - wire framebuffer resize events
 * - present frames from SBEngine to the host
 *
 * Note:
 * - Use only at the "host shell" layer (editors, tools, wrappers).
 * - SBEngine core remains completely UI-agnostic.
 */

package com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils;

import javax.swing.*;

import com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbswingcompat.SBViewportPanel;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

import java.awt.*;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Minimal Swing-side utilities for mounting an SBViewportSurface into a Swing UI
 * and wiring HiDPI-aware framebuffer resizing + frame presentation.
 *
 * Use ONLY from your Swing editor layer; your engine stays Swing-free.
 */
public final class ViewPortHostUtil {
    private ViewPortHostUtil() {}

    /** Ensure a runnable is executed on the EDT. */
    public static void onEDT(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) r.run();
        else SwingUtilities.invokeLater(r);
    }

    /** Create and show a JFrame that hosts the given surface. Returns the frame. (Call on EDT.) */
    public static JFrame createWindow(String title, SBCanvasSurface surface, int logicalW, int logicalH, boolean maximize) {
        Objects.requireNonNull(surface, "surface");
        JFrame frame = new JFrame(title != null ? title : "SBEngine");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JComponent comp = extractSwingComponent(surface);
        comp.setPreferredSize(new Dimension(Math.max(1, logicalW), Math.max(1, logicalH)));

        frame.setContentPane(comp);
        frame.pack();
        if (maximize) frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Let surface know it’s open (logical size is now valid)
        surface.open(comp.getWidth(), comp.getHeight(), title);
        return frame;
    }

    /** Attach surface to an existing Swing container (BorderLayout.CENTER). */
    public static void mount(Container parent, SBCanvasSurface surface) {
        Objects.requireNonNull(parent, "parent");
        parent.add(extractSwingComponent(surface), BorderLayout.CENTER);
        parent.revalidate();
        parent.repaint();
    }

    /**
     * Wire surface resize → engine framebuffer resize (device pixels).
     * Call this once after mounting; pass a lambda that resizes your SB2DCanvas.
     */
    public static void bindHiDpiResize(SBCanvasSurface surface, Consumer<Dimension> resizeFramebufferFn) {
        Objects.requireNonNull(surface, "surface");
        Objects.requireNonNull(resizeFramebufferFn, "resizeFramebufferFn");

        // initial
        resizeFramebufferFn.accept(deviceFramebufferSize(surface));

        // live updates
        surface.onResize(s -> resizeFramebufferFn.accept(deviceFramebufferSize(s)));
    }

    /** Convenience: mount + bind in one call. */
    public static void mountAndBind(Container parent, SBCanvasSurface surface, Consumer<Dimension> resizeFramebufferFn) {
        mount(parent, surface);
        bindHiDpiResize(surface, resizeFramebufferFn);
    }

    /** Present a new frame from your engine to the surface (thread-safe for callers). */
    public static void present(SBCanvasSurface surface, SBRawImage frame) {
        surface.present(frame);
    }

    /** Helper to compute device-pixel framebuffer size from the surface’s logical size + scale. */
    public static Dimension deviceFramebufferSize(SBCanvasSurface s) {
        int fbW = Math.max(1, s.getLogicalWidth()  * Math.max(1, s.getDeviceScaleX()));
        int fbH = Math.max(1, s.getLogicalHeight() * Math.max(1, s.getDeviceScaleY()));
        return new Dimension(fbW, fbH);
    }

    // ---- Internal adapter: pull the Swing component from our Swing-backed implementation ----
    private static JComponent extractSwingComponent(SBCanvasSurface surface) {
        if (surface instanceof SBViewportPanel panel) {
            return panel.getSwingComponent(); // public bridge kept inside SBViewportPanel
        }
        throw new IllegalArgumentException(
            "Unknown SBViewportSurface implementation for Swing mounting: " + surface.getClass().getName());
    }
}
