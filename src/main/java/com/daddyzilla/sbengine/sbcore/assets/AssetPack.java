// File: com/daddyzilla/sbengine/sbcore/assets/AssetPack.java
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
