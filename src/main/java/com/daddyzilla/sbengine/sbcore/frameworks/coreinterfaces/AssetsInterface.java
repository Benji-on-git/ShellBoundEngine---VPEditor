/**
 * ============================================================
 *  SBEngine – AssetsInterface
 * ============================================================
 *  Layer: Frameworks / CoreInterfaces
 *
 *  Purpose
 *  -------
 *  Defines a minimal contract for asset retrieval in SBEngine.
 *  Provides a type-safe interface for looking up preloaded or
 *  dynamically created assets (e.g. images, textures) by string key.
 *
 *  What it defines
 *  ---------------
 *  • {@link #get(String)}  
 *    Retrieves an {@link SBRawImage} associated with the given key.  
 *    - Keys are implementation-specific (e.g. "icons.save", "ui.cursor").  
 *    - Returns {@code null} if no asset is bound to the key.
 *
 *  Usage
 *  -----
 *  Typically resolved through a facade or injected into subsystems:
 *
 *    AssetsInterface assets = accessManager.resolve(AssetsInterface.class);
 *    SBRawImage icon = assets.get("icons.save");
 *    if (icon != null) {
 *        // draw with SBGraphics2D
 *    }
 *
 *  When to implement
 *  -----------------
 *  Modules or services providing asset management (such as image
 *  registries, resource packs, or editor asset pipelines) should
 *  implement this interface to expose their assets to the rest of
 *  the engine.
 *
 *  Rationale
 *  ---------
 *  Keeps asset lookup decoupled from specific registry or loading
 *  implementations. Consumers only depend on this lightweight
 *  interface, while concrete providers handle caching, loading,
 *  or fallback logic internally.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

public interface AssetsInterface {
    SBRawImage get(String key);
}
