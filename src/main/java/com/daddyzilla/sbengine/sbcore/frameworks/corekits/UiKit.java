/**
 * ============================================================
 *  SBEngine â€“ UiKit
 * ============================================================
 *  Layer: Frameworks / CoreKits
 *
 *  Purpose
 *  -------
 *  Registers core UI-facing interfaces (renderer + assets) onto
 *  the dynamic method bus. Provides a minimal, centralized way
 *  for modules, plugins, and scripts to access the current
 *  {@link RendererInterface} and {@link AssetsInterface}
 *  implementations without direct coupling.
 *
 *  What it does
 *  ------------
 *  â€¢ Stores concrete instances of:
 *      - {@link RendererInterface} (low-level drawing backend).
 *      - {@link AssetsInterface}   (asset lookup/management).
 *
 *  â€¢ Provides:
 *      - {@link #provide(RendererInterface, AssetsInterface)}  
 *        â†’ supply the implementations once during boot.
 *
 *      - {@link #install(AccessManager)}  
 *        â†’ registers methods and aliases for global access:
 *          â€¢ {@code ui.renderer.get} â†’ returns renderer instance.  
 *          â€¢ {@code ui.assets.get}   â†’ returns assets instance.  
 *          â€¢ Aliases: {@code renderer.ui}, {@code assets.ui}.
 *
 *  Usage
 *  -----
 *    UiKit.provide(rendererImpl, assetsImpl);
 *    UiKit.install(accessManager);
 *
 *    RendererInterface r = (RendererInterface) accessManager.invoke("ui.renderer.get");
 *    AssetsInterface   a = (AssetsInterface)   accessManager.invoke("ui.assets.get");
 *
 *  Rationale
 *  ---------
 *  Keeps UI-level contracts (renderer + assets) accessible to
 *  all subsystems without introducing compile-time dependencies.
 *  This makes SBEngine modules more flexible and pluggable,
 *  while ensuring consistent global access via the bus.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corekits;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces.AssetsInterface;
import com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces.RendererInterface;

/** Minimal facade: store concrete impls and register access points. */
public final class UiKit {
    private UiKit() {}

    private static volatile RendererInterface RENDERER;
    private static volatile AssetsInterface   ASSETS;

    /** Call once during boot (before install) to supply the implementations. */
    public static void provide(RendererInterface renderer, AssetsInterface assets) {
        RENDERER = renderer;
        ASSETS   = assets;
    }

    /** Expose to the access bus so modules can fetch them via SBAccess/AccessManager. */
    public static void install(AccessManager am) {
        am.registerMethod("ui.renderer.get",__unused -> RENDERER);
        am.registerMethod("ui.assets.get",   __unused -> ASSETS);

        // convenient aliases
        am.alias("renderer.ui", "ui.renderer.get");
        am.alias("assets.ui",   "ui.assets.get");
    }
}

