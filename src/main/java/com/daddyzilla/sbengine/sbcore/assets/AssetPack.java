/**
 * ================================================================
 * 
 *                             AssetPack
 * 
 * ================================================================
 * Lightweight, AWT-free container for engine/editor assets such as
 * icons, thumbnails, or small UI textures.
 *
 * PURPOSE
 *   - Centralize image/icon storage without relying on AWT or Swing.
 *   - Allow engine/editor subsystems (e.g., tool panels, HUDs) to
 *     retrieve icons by symbolic key instead of hardcoded paths.
 *   - Keeps assets decoupled from filesystem access. You can build
 *     packs programmatically or load from custom pipelines.
 *
 * DATA MODEL
 *   - Backed by a simple {@code Map<String, SBRawImage>}.
 *   - Keys are arbitrary identifiers (e.g., "ui.canvas.tiled", 
 *     "toolbar.brush", "file.save").
 *   - Values are {@link SBRawImage} objects (raw pixel data).
 *
 * METHODS
 *   - {@code addIcon(key, img)}: Registers or replaces an asset.
 *   - {@code getIcon(key)}: Retrieves an asset (may be null).
 *   - {@code hasIcon(key)}: Checks whether a key exists.
 *
 * USE CASES
 *   - Preload all editor UI icons into a single pack.
 *   - Share one pack across multiple modules (tools, panels, HUD).
 *   - Swap packs for theming (dark mode vs. light mode, etc.).
 *
 * NOTE
 *   - This is intentionally minimal; does not handle I/O, caching,
 *     or reference counting. Higher-level managers can wrap it.
 */
package com.daddyzilla.sbengine.sbcore.assets;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

import java.util.HashMap;
import java.util.Map;

/** Minimal AWT-free asset pack for icons/images. */
public final class AssetPack {
    private final Map<String, SBRawImage> icons = new HashMap<>();

    /** Add/replace an icon by key. Keys are arbitrary (e.g., "ui.canvas.tiled"). */
    public AssetPack addIcon(String key, SBRawImage img) {
        if (key != null && img != null) icons.put(key, img);
        return this;
    }

    /** Get an icon by key; may return null if missing. */
    public SBRawImage getIcon(String key) {
        return icons.get(key);
    }

    /** Convenience: true if we have the icon. */
    public boolean hasIcon(String key) {
        return icons.containsKey(key);
    }
}
