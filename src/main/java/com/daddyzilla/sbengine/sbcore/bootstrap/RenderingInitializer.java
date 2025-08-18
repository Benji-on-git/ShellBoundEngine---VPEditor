package com.daddyzilla.sbengine.sbcore.bootstrap;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.servicelayer.RenderRegistry;
import com.daddyzilla.sbengine.sbcore.servicelayer.ImageRegistry;
import com.daddyzilla.sbengine.sbcore.servicelayer.helpers.HelperRegistry;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.CompositorRig;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBCompositorContext;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBCamera2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBBitmapSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbtextrenderer.SBTextRenderer;

import java.lang.reflect.Method;
import java.util.function.Function;

public final class RenderingInitializer {
    private RenderingInitializer() {}

    private static volatile boolean INITIALIZED = false;

    /** Call once after AccessManager.initialize(...). Safe to call multiple times. */
    public static void init() {
        if (INITIALIZED) return;
        synchronized (RenderingInitializer.class) {
            if (INITIALIZED) return;

            AccessManager am = AccessManager.getInstance();

            // === Registries (factories/services/helpers) =========================
            RenderRegistry.register(am);   // render:rig factory
            ImageRegistry.register(am);    // image factories + image/g2d shims
            HelperRegistry.register(am);   // CoreHelper via SBAccess.helpers()/util()/fix()/...

            // === Method bus: create a rig from a surface =========================
            am.registerMethod("render.rig", args -> {
                if (args.length < 1) throw new IllegalArgumentException("render.rig(surface)");
                SBCanvasSurface surface = (SBCanvasSurface) args[0];
                return am.create(
                    CompositorRig.class,
                    RenderRegistry.DOMAIN,
                    RenderRegistry.FACTORY_RIG,
                    surface
                );
            });

            // === Method bus: render one frame and present it =====================
            am.registerMethod("render.frame", args -> {
                if (args.length < 2)
                    throw new IllegalArgumentException("render.frame(rig, dt [, camera] [, clearARGB])");

                CompositorRig rig = (CompositorRig) args[0];

                Object dtArg = args[1];
                float dt;
                if (dtArg instanceof Float)  dt = ((Float) dtArg);
                else if (dtArg instanceof Double) dt = ((Double) dtArg).floatValue();
                else if (dtArg instanceof Number) dt = ((Number) dtArg).floatValue();
                else dt = Float.parseFloat(String.valueOf(dtArg));
                // (dt reserved for future time-based passes)

                SBCamera2D cam = (args.length >= 3 && args[2] instanceof SBCamera2D)
                    ? (SBCamera2D) args[2]
                    : new SBCamera2D() {
                        @Override public float getX()    { return 0f; }
                        @Override public float getY()    { return 0f; }
                        @Override public float getZoom() { return 1f; }
                    };

                int clear = (args.length >= 4 && args[3] instanceof Number)
                    ? ((Number) args[3]).intValue()
                    : 0xFF1E1E1E;

                if (rig.scene != null)  rig.scene.setCamera(cam);
                if (rig.canvas != null) rig.canvas.setCamera(cam);

                SBCanvasSurface s = rig.surface;
                SBCompositorContext ctx = new SBCompositorContext(
                    rig.canvas,
                    Math.max(1, s.getLogicalWidth()),
                    Math.max(1, s.getLogicalHeight()),
                    Math.max(1, s.getDeviceScaleX()),
                    Math.max(1, s.getDeviceScaleY()),
                    clear
                );

                rig.compositor.render(ctx);
                if (rig.canvas != null) {
                    com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage frame =
                        rig.canvas.getFrame();
                    if (frame != null) s.present(frame);
                }
                return null;
            });

            // === Method bus: text helpers ========================================
            am.registerMethod("text.draw", args -> {
                if (args.length < 6)
                    throw new IllegalArgumentException("text.draw(g, text, x, y, scale, argb)");
                SBGraphics2D g  = (SBGraphics2D) args[0];
                String text     = String.valueOf(args[1]);
                int x           = ((Number) args[2]).intValue();
                int y           = ((Number) args[3]).intValue();
                int scale       = ((Number) args[4]).intValue();
                int argb        = ((Number) args[5]).intValue();
                SBTextRenderer.drawText(g, text, x, y, scale, argb);
                return null;
            });

            am.registerMethod("text.measure", args -> {
                if (args.length < 2)
                    throw new IllegalArgumentException("text.measure(text, scale)");
                String text = String.valueOf(args[0]);
                int scale   = ((Number) args[1]).intValue();
                return SBTextRenderer.measure(text, scale);
            });

            // Text config shims
            am.registerMethod("text.setPixelSize", a -> { SBTextRenderer.setPixelSize(((Number)a[0]).intValue()); return null; });
            am.registerMethod("text.setSpacing", a -> { SBTextRenderer.setSpacing(((Number)a[0]).intValue()); return null; });
            am.registerMethod("text.setLineSpacingPixels", a -> { SBTextRenderer.setLineSpacingPixels(((Number)a[0]).intValue()); return null; });
            am.alias("text.setLineSpacing", "text.setLineSpacingPixels");
            am.registerMethod("text.setBitmapSet", a -> { SBTextRenderer.setBitmapSet((SBBitmapSet) a[0]); return null; });

            // --- alignment mappers (accept enum or case-insensitive string) -----
            final Function<Object, SBTextRenderer.HAlign> mapH = new Function<Object, SBTextRenderer.HAlign>() {
                @Override public SBTextRenderer.HAlign apply(Object v) {
                    if (v instanceof SBTextRenderer.HAlign) return (SBTextRenderer.HAlign) v;
                    String s = String.valueOf(v).toLowerCase();
                    if ("left".equals(s))   return SBTextRenderer.HAlign.LEFT;
                    if ("right".equals(s))  return SBTextRenderer.HAlign.RIGHT;
                    if ("center".equals(s)) return SBTextRenderer.HAlign.CENTER;
                    return SBTextRenderer.HAlign.LEFT;
                }
            };
            final Function<Object, SBTextRenderer.VAlign> mapV = new Function<Object, SBTextRenderer.VAlign>() {
                @Override public SBTextRenderer.VAlign apply(Object v) {
                    if (v instanceof SBTextRenderer.VAlign) return (SBTextRenderer.VAlign) v;
                    String s = String.valueOf(v).toLowerCase();
                    if ("top".equals(s))    return SBTextRenderer.VAlign.TOP;
                    if ("bottom".equals(s)) return SBTextRenderer.VAlign.BOTTOM;
                    if ("middle".equals(s) || "center".equals(s)) return SBTextRenderer.VAlign.MIDDLE;
                    return SBTextRenderer.VAlign.TOP;
                }
            };

            // Rich text helpers
            am.registerMethod("text.drawInRect", a -> {
                // text.drawInRect(g, text, x, y, w, h, scale, argb, hAlign, vAlign)
                if (a.length < 10) throw new IllegalArgumentException("text.drawInRect(g, text, x, y, w, h, scale, argb, hAlign, vAlign)");
                SBGraphics2D g = (SBGraphics2D) a[0];
                String text    = String.valueOf(a[1]);
                int x = ((Number)a[2]).intValue(), y = ((Number)a[3]).intValue();
                int w = ((Number)a[4]).intValue(), h = ((Number)a[5]).intValue();
                int scale = ((Number)a[6]).intValue(), argb = ((Number)a[7]).intValue();
                SBTextRenderer.HAlign ha = mapH.apply(a[8]);
                SBTextRenderer.VAlign va = mapV.apply(a[9]);
                SBTextRenderer.drawTextInRect(g, text, x, y, w, h, scale, argb, ha, va);
                return null;
            });

            am.registerMethod("text.drawWrapped", a -> {
                // text.drawWrapped(g, text, x, y, maxWidth, scale, argb) -> int
                if (a.length < 7) throw new IllegalArgumentException("text.drawWrapped(g, text, x, y, maxWidth, scale, argb)");
                SBGraphics2D g = (SBGraphics2D) a[0];
                String text    = String.valueOf(a[1]);
                int x = ((Number)a[2]).intValue(), y = ((Number)a[3]).intValue();
                int maxW = ((Number)a[4]).intValue();
                int scale = ((Number)a[5]).intValue(), argb = ((Number)a[6]).intValue();
                return SBTextRenderer.drawWrapped(g, text, x, y, maxW, scale, argb);
            });

            // === Method bus: g2d convenience (explicit names) ====================
            am.registerMethod("g2d.setColor", args -> {
                if (args.length < 2)
                    throw new IllegalArgumentException("g2d.setColor(g, argb)");
                SBGraphics2D g = (SBGraphics2D) args[0];
                int argb       = ((Number) args[1]).intValue();
                g.setColor(argb);
                return null;
            });

            am.registerMethod("g2d.fillRect", args -> {
                if (args.length < 5)
                    throw new IllegalArgumentException("g2d.fillRect(g, x, y, w, h)");
                SBGraphics2D g = (SBGraphics2D) args[0];
                int x = ((Number) args[1]).intValue();
                int y = ((Number) args[2]).intValue();
                int w = ((Number) args[3]).intValue();
                int h = ((Number) args[4]).intValue();
                g.fillRect(x, y, w, h);
                return null;
            });

            // === Method bus: generic scene.render alias (duck-typed) =============
            am.registerMethod("scene.render", args -> {
                if (args.length < 3)
                    throw new IllegalArgumentException("scene.render(scene, g2d, camera)");
                Object scene = args[0];
                SBGraphics2D g = (SBGraphics2D) args[1];
                Object cam     = args[2];
                try {
                    // render(SBGraphics2D, camClass)
                    try {
                        Method m = scene.getClass().getMethod("render", SBGraphics2D.class, cam.getClass());
                        m.invoke(scene, g, cam);
                        return null;
                    } catch (NoSuchMethodException ignored) { /* next */ }

                    // render(SBGraphics2D, SBCamera2D)
                    try {
                        Method m = scene.getClass().getMethod("render", SBGraphics2D.class, SBCamera2D.class);
                        m.invoke(scene, g, cam);
                        return null;
                    } catch (NoSuchMethodException ignored) { /* next */ }

                    // render(SBGraphics2D)
                    try {
                        Method m = scene.getClass().getMethod("render", SBGraphics2D.class);
                        m.invoke(scene, g);
                        return null;
                    } catch (NoSuchMethodException ignored) { /* give up */ }
                } catch (Throwable t) {
                    // Best-effort; swallow to keep pipeline resilient
                }
                return null;
            });

            // === Alias pack =======================================================
            // Canonical render aliases
            am.alias("render.createRig", "render.rig");
            am.alias("render.draw",      "render.frame");

            // Global short names
            am.alias("draw",    "render.draw");
            am.alias("frame",   "render.frame");
            am.alias("present", "render.frame");

            // Generic scene render alias used by pipelines
            am.alias("render", "scene.render");

            // Intent-based & short g2d names
            am.alias("tool.color",    "g2d.setColor");
            am.alias("tool.fillRect", "g2d.fillRect");
            am.alias("color",         "g2d.setColor");   // ultra-short used in pipelines
            am.alias("fill",          "g2d.fillRect");   // ultra-short used in pipelines

            // Friendly synonyms
            am.alias("ToolColor",  "tool.color");
            am.alias("BrushColor", "tool.color");
            am.alias("PenColor",   "tool.color");
            am.alias("ToolFill",   "tool.fillRect");
            am.alias("Fill",       "tool.fillRect");

            INITIALIZED = true;
        }
    }
}
