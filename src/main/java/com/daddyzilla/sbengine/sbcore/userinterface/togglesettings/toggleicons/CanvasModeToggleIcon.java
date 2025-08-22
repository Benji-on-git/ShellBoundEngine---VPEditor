package com.daddyzilla.sbengine.sbcore.userinterface.togglesettings.toggleicons;

import com.daddyzilla.sbengine.sbcore.frameworks.corecanvas.CanvasMode;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.userinterface.toggles.ToggleBase;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.function.Consumer;

/** Canvas mode toggle that displays an icon (PNG) instead of text. */
public final class CanvasModeToggleIcon extends ToggleBase {

    private CanvasMode mode = CanvasMode.TILED;
    private final Consumer<CanvasMode> onChange;

    private final SBRawImage iconTiled;    // expected PNG already loaded as SBRawImage
    private final SBRawImage iconFree;     // expected PNG already loaded as SBRawImage

    private int iconPad = 6;               // inner padding around icon (px)
    private boolean allowUpscale = false;  // set true if you want icons to scale up to fill

    public CanvasModeToggleIcon(CanvasMode initial,
                                SBRawImage iconTiled,
                                SBRawImage iconFree,
                                Consumer<CanvasMode> onChange) {
        this.mode = (initial != null ? initial : CanvasMode.TILED);
        this.iconTiled = iconTiled;
        this.iconFree  = iconFree;
        this.onChange  = onChange;

        // keep a short fallback label in case icons are null
        this.label = "Canvas";
    }

    /** Optional: control whether small icons are upscaled to fit the pill height. */
    public CanvasModeToggleIcon setAllowUpscale(boolean allow) { this.allowUpscale = allow; return this; }
    /** Optional: set inner padding around the icon. */
    public CanvasModeToggleIcon setIconPadding(int pad) { this.iconPad = Math.max(0, pad); return this; }

    @Override public void draw(SBGraphics2D g) {
        boolean on = (mode == CanvasMode.FREEDRAW);
        // pill background/border
        g.setColor(on ? bgOn : bgOff);
        FrameworkUtils.fillRoundRect(g, x, y, w, h, corner, corner);
        g.setColor(stroke);
        FrameworkUtils.drawRoundRect(g, x, y, w, h, corner, corner);

        // choose icon
        SBRawImage icon = (mode == CanvasMode.TILED) ? iconTiled : iconFree;
        if (icon != null) {
            drawIconCentered(g, icon);
        } else {
            // Fallback to text if icon missing
            g.setColor(fg);
            FrameworkUtils.drawString(g, label, x + 10, y + h/2 + 4);
        }
    }

    private void drawIconCentered(SBGraphics2D g, SBRawImage icon) {
        int iw = icon.getWidth();
        int ih = icon.getHeight();
        if (iw <= 0 || ih <= 0) return;

        // target box inside pill
        int boxW = Math.max(1, w - iconPad * 2);
        int boxH = Math.max(1, h - iconPad * 2);

        // scale preserving aspect
        float sx = boxW / (float) iw;
        float sy = boxH / (float) ih;
        float s  = Math.min(sx, sy);

        if (!allowUpscale) s = Math.min(1.0f, s);

        int dw = Math.max(1, Math.round(iw * s));
        int dh = Math.max(1, Math.round(ih * s));

        int dx = x + (w - dw) / 2;
        int dy = y + (h - dh) / 2;

        if (dw == iw && dh == ih) {
            // no scaling needed
            FrameworkUtils.drawImageAt(g, icon, dx, dy);
        } else {
            // scale with NN (fast & consistent with your utils)
            SBRawImage scaled = FrameworkUtils.scaleImageNN(icon, dw, dh);
            if (!FrameworkUtils.drawImageAt(g, scaled, dx, dy)) {
                FrameworkUtils.drawImageScaled(g, scaled, dx, dy, dw, dh);
            }
        }
    }

    @Override protected boolean onClick() {
        mode = (mode == CanvasMode.TILED) ? CanvasMode.FREEDRAW : CanvasMode.TILED;
        if (onChange != null) onChange.accept(mode);
        return true;
    }
}
