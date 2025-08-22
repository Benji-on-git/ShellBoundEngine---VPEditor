/**
 * ============================================================
 *  SBEngine – ImageUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides central helpers for drawing and manipulating raw
 *  images ({@link SBRawImage}). Acts as a thin, stable wrapper
 *  around {@link FrameworkUtils}’s image operations so that
 *  higher-level code can depend on a single facade without
 *  needing to import the full framework helper set.
 *
 *  Features
 *  --------
 *  • Drawing:
 *      - {@link #drawAt(SBGraphics2D, SBRawImage, int, int)}  
 *        Draw an image at (x,y) without scaling.  
 *
 *      - {@link #drawScaled(SBGraphics2D, SBRawImage, int, int, int, int)}  
 *        Draw an image scaled into the specified rectangle.  
 *
 *      - {@link #drawCentered(SBGraphics2D, SBRawImage, int, int, int, int, boolean, int)}  
 *        Draw centered inside a box, maintaining aspect ratio
 *        and optional upscaling, with padding.  
 *
 *  • Image operations (delegates to FrameworkUtils):  
 *      - {@link #scaleImageNN(SBRawImage, int, int)} – nearest-neighbor resize.  
 *      - {@link #applyOpacity(SBRawImage, float)} – apply alpha (0..1).  
 *      - {@link #scaleAndApplyOpacityNN(SBRawImage, int, int, float)} – combine scale + opacity.  
 *      - {@link #copyImage(SBRawImage)} – full copy.  
 *      - {@link #readARGB(SBRawImage, int, int)} – read pixel ARGB.  
 *      - {@link #writeARGB(SBRawImage, int, int, int)} – write pixel ARGB.  
 *
 *  Usage
 *  -----
 *    ImageUtils.drawAt(g, sprite, 100, 50);
 *    ImageUtils.drawCentered(g, icon, 0, 0, 64, 64, false, 4);
 *
 *    SBRawImage thumb = ImageUtils.scaleAndApplyOpacityNN(img, 32, 32, 0.5f);
 *    int argb = ImageUtils.readARGB(img, 10, 20);
 *    ImageUtils.writeARGB(img, 10, 20, 0xFFFFFFFF);
 *
 *  Rationale
 *  ---------
 *  Keeps image drawing and manipulation logic centralized,
 *  providing a minimal stable API surface for all consumers
 *  (UI, layers, thumbnails, overlays). Delegates to the full
 *  {@code FrameworkUtils} class under the hood, so functionality
 *  remains consistent across the engine.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * ImageUtils — central helpers for icon and raw image drawing.
 *
 * Thin wrapper that forwards to FrameworkUtils' image operations so callers
 * can depend on a single ImageUtils facade.
 */
public final class ImageUtils {
    private ImageUtils() {}

    /* -------------------- Drawing -------------------- */

    /** Draw an image at (x,y) without scaling. */
    public static boolean drawAt(SBGraphics2D g, SBRawImage img, int x, int y) {
        if (img == null) return false;
        return FrameworkUtils.drawImageAt(g, img, x, y);
    }

    /** Draw an image scaled into (w,h) box. */
    public static void drawScaled(SBGraphics2D g, SBRawImage img, int x, int y, int w, int h) {
        if (img == null) return;
        FrameworkUtils.drawImageScaled(g, img, x, y, w, h);
    }

    /** Convenience: draw centered inside given box, keeping aspect. */
    public static void drawCentered(SBGraphics2D g, SBRawImage img,
                                    int boxX, int boxY, int boxW, int boxH,
                                    boolean allowUpscale, int padding) {
        if (img == null) return;
        int iw = img.getWidth();
        int ih = img.getHeight();
        if (iw <= 0 || ih <= 0) return;

        int availW = Math.max(1, boxW - padding * 2);
        int availH = Math.max(1, boxH - padding * 2);

        float sx = availW / (float) iw;
        float sy = availH / (float) ih;
        float s  = Math.min(sx, sy);
        if (!allowUpscale) s = Math.min(1.0f, s);

        int dw = Math.max(1, Math.round(iw * s));
        int dh = Math.max(1, Math.round(ih * s));

        int dx = boxX + (boxW - dw) / 2;
        int dy = boxY + (boxH - dh) / 2;

        if (dw == iw && dh == ih) {
            FrameworkUtils.drawImageAt(g, img, dx, dy);
        } else {
            SBRawImage scaled = FrameworkUtils.scaleImageNN(img, dw, dh);
            if (!FrameworkUtils.drawImageAt(g, scaled, dx, dy)) {
                FrameworkUtils.drawImageScaled(g, scaled, dx, dy, dw, dh);
            }
        }
    }

    /* -------------------- Image ops (delegates) -------------------- */

    /** Nearest-neighbor scaled copy. */
    public static SBRawImage scaleImageNN(SBRawImage src, int newW, int newH) {
        return FrameworkUtils.scaleImageNN(src, newW, newH);
    }

    /** Apply opacity (0..1) to a copy. */
    public static SBRawImage applyOpacity(SBRawImage src, float opacity) {
        return FrameworkUtils.applyOpacity(src, opacity);
    }

    /** NN scale + apply opacity (0..1) in one go. */
    public static SBRawImage scaleAndApplyOpacityNN(SBRawImage src, int newW, int newH, float opacity) {
        return FrameworkUtils.scaleAndApplyOpacityNN(src, newW, newH, opacity);
    }

    /** Full pixel-for-pixel copy. */
    public static SBRawImage copyImage(SBRawImage src) {
        return FrameworkUtils.copyImage(src);
    }

    /** Read ARGB pixel (0xAARRGGBB) at (x,y). */
    public static int readARGB(SBRawImage img, int x, int y) {
        return FrameworkUtils.readARGB(img, x, y);
    }

    /** Write ARGB pixel (0xAARRGGBB) at (x,y). */
    public static void writeARGB(SBRawImage img, int x, int y, int argb) {
        FrameworkUtils.writeARGB(img, x, y, argb);
    }
}
