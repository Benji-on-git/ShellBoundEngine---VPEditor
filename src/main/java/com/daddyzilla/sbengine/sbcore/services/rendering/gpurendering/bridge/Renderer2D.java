package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;

public interface Renderer2D {
    /** Begin a new frame for a framebuffer of size (fbW x fbH). */
    void begin(int fbW, int fbH);

    /** Optional whole-frame clear. */
    void clear(int argb);

    /** Push/pop a clipping rectangle in pixel coords (top-left origin). */
    void pushClip(int x, int y, int w, int h);
    void popClip();

    /** Fill a solid rectangle (ARGB). */
    void fillRect(int x, int y, int w, int h, int argb);

    /** Blit an SBRawImage with ARGB tint (use 0xFFFFFFFF for no tint). */
    void blit(RawImage img, int x, int y, int w, int h, int tintARGB);

    /** Convenience: opaque blit (no tint). */
    default void blitOpaque(RawImage img, int x, int y, int w, int h) {
        blit(img, x, y, w, h, 0xFFFFFFFF);
    }

    /** End frame (GPU: submit/present; CPU: flush). */
    void end();
}
