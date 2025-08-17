package com.daddyzilla.sbengine.sbcore.bootstrap;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.servicelayer.RenderRegistry;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.CompositorRig;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBCompositorContext;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.SBCamera2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

/**
 * Boot-time wiring for SBCore rendering.
 * Registers the "render:rig" factory and method-bus handlers so callers can use SBAccess.use(...).
 */
public final class RenderingInitializer {
    private RenderingInitializer() {}

    private static volatile boolean INITIALIZED = false;

    /** Call once after AccessManager.initialize(...). Safe to call multiple times. */
    public static void init() {
        if (INITIALIZED) return;
        synchronized (RenderingInitializer.class) {
            if (INITIALIZED) return;

            // 1) Register render rig factory (SBRawImage -> SBGraphics2D via createGraphics)
            RenderRegistry.register(
                AccessManager.getInstance(),
                SBRawImage::createGraphics
            );

            // 2) Method-bus: create a rig from a surface
            AccessManager am = AccessManager.getInstance();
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

            // 3) Method-bus: render one frame and present it
            am.registerMethod("render.frame", args -> {
                if (args.length < 2) {
                    throw new IllegalArgumentException("render.frame(rig, dt [, camera] [, clearARGB])");
                }

                // Rig
                CompositorRig rig = (CompositorRig) args[0];

                // dt can be Float/Double/Number/String (currently unused, but we accept it)
                Object dtArg = args[1];
                float dt;
                if (dtArg instanceof Float f) dt = f;
                else if (dtArg instanceof Double d) dt = d.floatValue();
                else if (dtArg instanceof Number n) dt = n.floatValue();
                else dt = Float.parseFloat(String.valueOf(dtArg));
                // (dt reserved for future time-based passes)

                // Optional camera; default to (0,0,1)
                SBCamera2D cam = (args.length >= 3 && args[2] instanceof SBCamera2D c)
                    ? c
                    : new SBCamera2D() {
                        @Override public float getX()    { return 0f; }
                        @Override public float getY()    { return 0f; }
                        @Override public float getZoom() { return 1f; }
                    };

                // Optional clear color
                int clear = (args.length >= 4 && args[3] instanceof Number num)
                    ? num.intValue()
                    : 0xFF1E1E1E;

                // Keep canvas/scene in sync with camera (even if current compositor just clears)
                if (rig.scene != null)  rig.scene.setCamera(cam);
                if (rig.canvas != null) rig.canvas.setCamera(cam);

                // Build context expected by SBCompositor (canvas + sizes + scale + clear)
                SBCanvasSurface s = rig.surface;
                SBCompositorContext ctx = new SBCompositorContext(
                    rig.canvas,
                    Math.max(1, s.getLogicalWidth()),
                    Math.max(1, s.getLogicalHeight()),
                    Math.max(1, s.getDeviceScaleX()),
                    Math.max(1, s.getDeviceScaleY()),
                    clear
                );

                // Render then present
                rig.compositor.render(ctx);
                var frame = rig.canvas.getFrame();
                if (frame != null) s.present(frame);

                return null;
            });

            // Friendly aliases
            am.alias("render.createRig", "render.rig");
            am.alias("render.draw",      "render.frame");

            INITIALIZED = true;
        }
    }
}
