package com.daddyzilla.sbengine.modules.viewport.vpui.viewportcomponents;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpbackend.SB2DCanvas;
import com.daddyzilla.sbengine.modules.viewport.vpcore.Renderer;

import javax.swing.*;
import java.awt.*;

/**
 * Builds the top-right viewport toolbar with grid, axis, snapping, interpolation, and recenter buttons.
 * Compatible with the AWT-free SB2DCanvas (no Text AA controls yet).
 */
public class VPViewportButtons {

    private final VPManager vp;

    public VPViewportButtons(VPManager vp) {
        this.vp = vp;
    }

    public JToolBar build() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setRollover(true);
        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));

        // Push to right side
        bar.add(Box.createHorizontalGlue());

        /* ── Grid toggle ───────────────────────────────────────────── */
        JToggleButton gridBtn = new JToggleButton("Grid");
        gridBtn.setSelected(true);
        gridBtn.addActionListener(_ ->
            vp.getGridSettings().enabled = gridBtn.isSelected());
        bar.add(gridBtn);

        /* ── Axis toggle ───────────────────────────────────────────── */
        JToggleButton axisBtn = new JToggleButton("Axis");
        axisBtn.setSelected(true);
        axisBtn.addActionListener(_ ->
            vp.getGridSettings().showAxis = axisBtn.isSelected());
        bar.add(axisBtn);

        /* ── Pixel Snap toggle ─────────────────────────────────────── */
        JToggleButton snapBtn = new JToggleButton("Snap");
        snapBtn.setToolTipText("Toggle pixel-perfect snapping");
        snapBtn.setSelected(isPixelSnappingInitiallyOn());
        snapBtn.addActionListener(_ -> withCanvas(c -> {
            c.setPixelSnappingEnabled(snapBtn.isSelected());
            c.markDirty();
        }));
        bar.add(snapBtn);

        /* ── Interpolation dropdown ────────────────────────────────── */
        JButton interpBtn = new JButton(labelForCurrentInterpolation());
        interpBtn.setToolTipText("Scaling quality / interpolation mode");
        JPopupMenu interpMenu = new JPopupMenu();

        addInterpItem(interpMenu, "Nearest",  SB2DCanvas.InterpolationMode.NEAREST,  interpBtn);
        addInterpItem(interpMenu, "Bilinear", SB2DCanvas.InterpolationMode.BILINEAR, interpBtn);
        addInterpItem(interpMenu, "Bicubic",  SB2DCanvas.InterpolationMode.BICUBIC,  interpBtn);
        addInterpItem(interpMenu, "Lanczos",  SB2DCanvas.InterpolationMode.LANCZOS,  interpBtn);

        interpBtn.addActionListener(e -> {
            Component src = (Component) e.getSource();
            interpMenu.show(src, 0, src.getHeight());
        });
        bar.add(interpBtn);

        /* ── Re-center camera ──────────────────────────────────────── */
        JButton recenter = new JButton("Re-center");
        recenter.setToolTipText("Center camera on world (0,0)");
        recenter.addActionListener(_ -> vp.centerCameraOnOrigin());
        bar.add(recenter);

        return bar;
    }

    /* Helper: Add an interpolation option to the dropdown menu */
    private void addInterpItem(JPopupMenu menu, String label, SB2DCanvas.InterpolationMode mode, JButton interpBtn) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(_ -> withCanvas(c -> {
            c.setInterpolationMode(mode);
            c.markDirty();
            interpBtn.setText(labelFor(mode));
        }));
        menu.add(item);
    }

    /* Helper: Run a lambda if renderer is SB2DCanvas */
    private void withCanvas(java.util.function.Consumer<SB2DCanvas> fn) {
        Renderer r = vp.getRenderer();
        if (r instanceof SB2DCanvas c) {
            fn.accept(c);
        }
    }

    private boolean isPixelSnappingInitiallyOn() {
        Renderer r = vp.getRenderer();
        if (r instanceof SB2DCanvas c) return c.isPixelSnappingEnabled();
        return false;
    }

    private String labelForCurrentInterpolation() {
        Renderer r = vp.getRenderer();
        if (r instanceof SB2DCanvas c) return labelFor(c.getInterpolationMode());
        return "Interpolation";
    }

    private String labelFor(SB2DCanvas.InterpolationMode mode) {
        return switch (mode) {
            case NEAREST -> "Nearest";
            case BILINEAR -> "Bilinear";
            case BICUBIC  -> "Bicubic";
            case LANCZOS  -> "Lanczos";
        };
    }
}
