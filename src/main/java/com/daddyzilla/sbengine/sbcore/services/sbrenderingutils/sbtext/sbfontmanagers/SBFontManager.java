package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontmanagers;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBBitmapSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBVectorSet;

/**
 * Simple registry for font faces (wrapped as SBFontWrapper).
 * Keys are arbitrary strings chosen by you (e.g., "hud-5x7", "ui-vector", etc.).
 */
public final class SBFontManager {

    private final Map<String, SBFontWrapper> faces = new HashMap<>();
    private String defaultKey;   // optional
    private String fallbackKey;  // optional

    /** Register a bitmap (Bitmap) face. Default spacing = 1 pixel between Bitmap cells. */
    public SBFontWrapper registerBitmap(String key, SBBitmapSet set) {
        return registerBitmap(key, set, 1);
    }

    /** Register a bitmap (Bitmap) face with explicit per-Bitmap spacing (in pixels). */
    public SBFontWrapper registerBitmap(String key, SBBitmapSet set, int spacingPx) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(set, "set");
        SBFontWrapper w = SBFontWrapper.ofBitmap(set, Math.max(0, spacingPx));
        faces.put(key, w);
        return w;
    }

    /** Register a vector face. */
    public SBFontWrapper registerVector(String key, SBVectorSet set) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(set, "set");
        SBFontWrapper w = SBFontWrapper.ofVector(set);
        faces.put(key, w);
        return w;
    }

    /** Get a face by key (or null if missing). */
    public SBFontWrapper get(String key) {
        return faces.get(key);
    }

    /** Get a face by key, or default face if not found, or null if neither exists. */
    public SBFontWrapper getOrDefault(String key) {
        SBFontWrapper f = faces.get(key);
        if (f == null && defaultKey != null) {
            f = faces.get(defaultKey);
        }
        return f;
    }

    /** Remove a face by key. */
    public void unregister(String key) {
        faces.remove(key);
    }

    public boolean contains(String key) {
        return faces.containsKey(key);
    }

    /** Optional default face key (used by getOrDefault). */
    public void setDefaultKey(String key) {
        this.defaultKey = key;
    }

    public String getDefaultKey() { return defaultKey; }

    public SBFontWrapper defaultFace() {
        return defaultKey != null ? faces.get(defaultKey) : null;
    }

    /** Optional fallback face key (handy to pass into SBTextConnect.setFallbackFace). */
    public void setFallbackKey(String key) {
        this.fallbackKey = key;
    }

    public String getFallbackKey() { return fallbackKey; }

    public SBFontWrapper fallbackFace() {
        return fallbackKey != null ? faces.get(fallbackKey) : null;
    }

    /** Clear all faces. */
    public void clear() {
        faces.clear();
        defaultKey = null;
        fallbackKey = null;
    }
}
