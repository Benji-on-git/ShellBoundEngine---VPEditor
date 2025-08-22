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
        am.registerMethod("ui.renderer.get", args -> RENDERER);
        am.registerMethod("ui.assets.get",   args -> ASSETS);

        // convenient aliases
        am.alias("renderer.ui", "ui.renderer.get");
        am.alias("assets.ui",   "ui.assets.get");
    }
}
