/**
 * SBEngine Text System — FontManager
 *
 * Role:
 *   - Lightweight registry for font faces (bitmap or vector) keyed by string IDs
 *     such as "hud-5x7", "ui", "mono-vec".
 *   - Wraps raw faces in FontWrapper so callers can render via a unified API.
 *   - Supports optional default and fallback keys for resilient lookups.
 *
 * Features:
 *   - registerBitmap(key, BitmapSet [, spacingPx])
 *   - registerVector(key, VectorSet)
 *   - get(key), getOrDefault(key), contains(key), unregister(key)
 *   - defaultKey / fallbackKey helpers and accessors
 *
 * Typical Usage:
 *   FontManager fm = new FontManager();
 *   fm.registerBitmap("hud-5x7", BitmapFont.HUD_5x7, 1);
 *   fm.registerVector("ui", myVectorFace);
 *   fm.setDefaultKey("hud-5x7");
 *   fm.setFallbackKey("hud-5x7");
 *   FontWrapper face = fm.getOrDefault("ui"); // falls back to default if missing
 *
 * Notes:
 *   - AWT/Swing-free.
 *   - Map-backed; not thread-safe. If accessed from multiple threads,
 *     synchronize externally or wrap with a concurrent implementation.
 *   - FontWrapper must provide the unified rendering/metrics surface
 *     for both BitmapSet and VectorSet (see FontWrapper.ofBitmap/ofVector).
 *
 * Placement:
 *   - Belongs in `sbtext.fontmanagers` as the central font registry used by
 *     renderers, layout code, and higher-level UI systems.
 *
 * Dependencies:
 *   - BitmapSet (bitmap glyphs)
 *   - VectorSet (vector outlines)
 *   - FontWrapper (adapter/facade for either face type)
 */


package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontmanagers;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontsetlist.BitmapSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.fontsetlist.VectorSet;

/**
 * Simple registry for font faces (wrapped as SBFontWrapper).
 * Keys are arbitrary strings chosen by you (e.g., "hud-5x7", "ui-vector", etc.).
 */
public final class FontManager {

    private final Map<String, FontWrapper> faces = new HashMap<>();
    private String defaultKey;   // optional
    private String fallbackKey;  // optional

    /** Register a bitmap (Bitmap) face. Default spacing = 1 pixel between Bitmap cells. */
    public FontWrapper registerBitmap(String key, BitmapSet set) {
        return registerBitmap(key, set, 1);
    }

    /** Register a bitmap (Bitmap) face with explicit per-Bitmap spacing (in pixels). */
    public FontWrapper registerBitmap(String key, BitmapSet set, int spacingPx) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(set, "set");
        FontWrapper w = FontWrapper.ofBitmap(set, Math.max(0, spacingPx));
        faces.put(key, w);
        return w;
    }

    /** Register a vector face. */
    public FontWrapper registerVector(String key, VectorSet set) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(set, "set");
        FontWrapper w = FontWrapper.ofVector(set);
        faces.put(key, w);
        return w;
    }

    /** Get a face by key (or null if missing). */
    public FontWrapper get(String key) {
        return faces.get(key);
    }

    /** Get a face by key, or default face if not found, or null if neither exists. */
    public FontWrapper getOrDefault(String key) {
        FontWrapper f = faces.get(key);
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

    public FontWrapper defaultFace() {
        return defaultKey != null ? faces.get(defaultKey) : null;
    }

    /** Optional fallback face key (handy to pass into SBTextConnect.setFallbackFace). */
    public void setFallbackKey(String key) {
        this.fallbackKey = key;
    }

    public String getFallbackKey() { return fallbackKey; }

    public FontWrapper fallbackFace() {
        return fallbackKey != null ? faces.get(fallbackKey) : null;
    }

    /** Clear all faces. */
    public void clear() {
        faces.clear();
        defaultKey = null;
        fallbackKey = null;
    }
}
