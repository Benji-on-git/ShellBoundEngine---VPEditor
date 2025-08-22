/**
 * ============================================================
 *  SBEngine – RendMigrate
 * ============================================================
 *  Layer: Bootstrap / Initializers
 *
 *  Purpose
 *  -------
 *  Transitional initializer that exposes rendering helpers through
 *  the {@link RendererInterface}. Provides a migration path away
 *  from legacy graphics classes by binding all draw calls to the
 *  interface contract instead of concrete implementations.
 *
 *  What it does
 *  ------------
 *  Invoking {@code RendMigrate.install(accessManager)} will:
 *    1) Register renderer-interface draw methods on the
 *       {@link AccessManager} bus:
 *         • {@code "ri.drawText"}  – draw text into an {@link SBRawImage}
 *         • {@code "ri.fillRect"}  – fill a rectangle into an {@link SBRawImage}
 *         • {@code "ri.drawImage"} – draw an {@link SBRawImage} into another
 *    2) Resolve the active {@link RendererInterface} via
 *       {@code SBAccess.invoke("ui.renderer.get")}.
 *    3) Expose optional short aliases:
 *         • {@code "renderI.text"}, {@code "renderI.fill"}, {@code "renderI.image"}
 *
 *  When to call
 *  ------------
 *  Call once during engine boot, **after**
 *  {@link AccessManager#initialize(...)} and after a
 *  {@link RendererInterface} has been registered:
 *
 *    AccessManager.initialize(...);
 *    RendMigrate.install(accessManager);
 *
 *  Arguments
 *  ---------
 *  • {@code am}: an initialized {@link AccessManager} instance.
 *
 *  Thread-safety
 *  -------------
 *  Uses double-checked locking on the class object to ensure
 *  one-time initialization. Safe to invoke from bootstrap threads.
 *
 *  Error handling
 *  --------------
 *  • Each registered method validates argument counts and throws
 *    {@link IllegalArgumentException} if undersupplied.
 *  • Type mismatches (wrong argument types) will throw
 *    {@link ClassCastException}.
 *  • If no {@link RendererInterface} is available from
 *    {@code SBAccess.invoke("ui.renderer.get")}, calls become no-ops.
 *
 *  Rationale
 *  ---------
 *  Provides an interface-driven bridge for rendering operations,
 *  allowing the engine to migrate off legacy draw APIs while
 *  still supporting dynamic-bus scripting and plugins during
 *  the transition period.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces.RendererInterface;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;

public final class RendMigrate {
    private RendMigrate() {}
    private static volatile boolean INITIALIZED = false;

    public static void install(AccessManager am) {
        if (INITIALIZED) return;
        synchronized (RendMigrate.class) {
            if (INITIALIZED) return;

            // Interface-based draw helpers (no legacy classes in the signature)

            am.registerMethod("ri.drawText", a -> {
                // ri.drawText(dst, text, x, y, scale, argb)
                if (a.length < 6)
                    throw new IllegalArgumentException("ri.drawText(dst, text, x, y, scale, argb)");

                SBRawImage dst = (SBRawImage) a[0];
                String text    = String.valueOf(a[1]);
                int x          = ((Number)a[2]).intValue();
                int y          = ((Number)a[3]).intValue();
                int scale      = ((Number)a[4]).intValue();
                int argb       = ((Number)a[5]).intValue();

                RendererInterface r =
                    (RendererInterface) SBAccess.invoke("ui.renderer.get"); // OG bus lookup

                if (r != null) r.drawText(dst, x, y, text, argb, scale);
                return null;
            });

            am.registerMethod("ri.fillRect", a -> {
                // ri.fillRect(dst, x, y, w, h, argb)
                if (a.length < 6)
                    throw new IllegalArgumentException("ri.fillRect(dst, x, y, w, h, argb)");

                SBRawImage dst = (SBRawImage) a[0];
                int x          = ((Number)a[1]).intValue();
                int y          = ((Number)a[2]).intValue();
                int w          = ((Number)a[3]).intValue();
                int h          = ((Number)a[4]).intValue();
                int argb       = ((Number)a[5]).intValue();

                RendererInterface r =
                    (RendererInterface) SBAccess.invoke("ui.renderer.get");

                if (r != null) r.fillRect(dst, x, y, w, h, argb);
                return null;
            });

            am.registerMethod("ri.drawImage", a -> {
                // ri.drawImage(dst, img, x, y, w, h)
                if (a.length < 6)
                    throw new IllegalArgumentException("ri.drawImage(dst, img, x, y, w, h)");

                SBRawImage dst = (SBRawImage) a[0];
                SBRawImage img = (SBRawImage) a[1];
                int x          = ((Number)a[2]).intValue();
                int y          = ((Number)a[3]).intValue();
                int w          = ((Number)a[4]).intValue();
                int h          = ((Number)a[5]).intValue();

                RendererInterface r =
                    (RendererInterface) SBAccess.invoke("ui.renderer.get");

                if (r != null) r.drawImage(dst, img, x, y, w, h);
                return null;
            });

            // Short aliases (optional)
            am.alias("renderI.text",  "ri.drawText");
            am.alias("renderI.fill",  "ri.fillRect");
            am.alias("renderI.image", "ri.drawImage");

            INITIALIZED = true;
        }
    }
}
