package com.daddyzilla.sbengine.sbcore.servicelayer;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImageAccess;

/**
 * Wires image creation and common SBRawImage helpers into SBAccess:
 *  - Factory domain:   create("image","raw", w,h [,argb])
 *  - Method bus shims: image.new / image.width / image.height / image.pixels / image.blit
 *  - G2D creation:     g2d.from(image)
 */
public final class ImageRegistry {
    private ImageRegistry() {}

    public static final String DOMAIN      = "image";
    public static final String FACTORY_RAW = "raw";

    /** Call once at startup (e.g., inside RenderingInitializer.init()). */
    public static void register(AccessManager am) {
        // ---- Factory: image:raw -------------------------------------------------
        ServiceFactory<RawImage> rawFactory = (Object... params) -> {
            if (params.length < 2) throw new IllegalArgumentException("image:raw(w,h[,argb])");
            int w    = ((Number) params[0]).intValue();
            int h    = ((Number) params[1]).intValue();
            int argb = (params.length >= 3) ? ((Number) params[2]).intValue() : 0x00000000;
            return new RawImage(Math.max(1, w), Math.max(1, h), argb);
        };
        am.registerFactory(DOMAIN, FACTORY_RAW, rawFactory);

        // ---- Method bus: creators ----------------------------------------------
        am.registerMethod("image.new", (Object[] args) -> {
            if (args.length < 2) throw new IllegalArgumentException("image.new(w,h[,argb])");
            return rawFactory.create(args);
        });
        am.alias("img.new",      "image.new");
        am.alias("image.create", "image.new");
        am.alias("img.create",   "image.new");

        // ---- Method bus: queries ------------------------------------------------
        am.registerMethod("image.width",  (Object[] args) -> ((RawImage) args[0]).getWidth());
        am.registerMethod("image.height", (Object[] args) -> ((RawImage) args[0]).getHeight());
        am.registerMethod("image.pixels", (Object[] args) -> RawImageAccess.pixels((RawImage) args[0]));

        // ---- Method bus: blit ---------------------------------------------------
        // image.blit(src, dst, dx, dy)    -> full blit at (dx,dy)
        am.registerMethod("image.blit", (Object[] args) -> {
            if (args.length < 4) throw new IllegalArgumentException("image.blit(src, dst, dx, dy)");
            RawImage src = (RawImage) args[0];
            RawImage dst = (RawImage) args[1];
            int dx = ((Number) args[2]).intValue();
            int dy = ((Number) args[3]).intValue();
            RawImageAccess.blit(src, dst, dx, dy);
            return null;
        });

        // ---- Method bus: g2d creation ------------------------------------------
        am.registerMethod("g2d.from", (Object[] args) -> {
            if (args.length < 1) throw new IllegalArgumentException("g2d.from(image)");
            RawImage img = (RawImage) args[0];
            return img.createGraphics();
        });
        am.alias("g2d",      "g2d.from");
        am.alias("graphics", "g2d.from");
    }
}
