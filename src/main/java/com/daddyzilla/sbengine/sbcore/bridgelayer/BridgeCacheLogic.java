/**
 * ============================================================
 *  SBEngine - BridgeCacheLogic
 * ------------------------------------------------------------
 *  Final bridge layer for exposing plugin-facing caches.
 *
 *  Responsibilities:
 *   • Store fully wrapped SBComponentCacheLogic instances by name
 *   • Provide lookup/iteration for plugins and tools
 *
 *  Notes:
 *   • Names are case-insensitive; normalized to lower-case.
 *   • getAll() returns an unmodifiable view.
 *   • Engine-facing caches (SB*CacheLogic) should be wired to
 *     AccessManager in your bootstrap (CacheInitializer).
 * ============================================================
 */
package com.daddyzilla.sbengine.sbcore.bridgelayer;

import com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachelogic.SBComponentCacheLogic;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class BridgeCacheLogic {

    private static final Map<String, SBComponentCacheLogic<?>> bridgeCaches = new ConcurrentHashMap<>();

    private BridgeCacheLogic() {}

    /** Register a plugin-facing cache wrapper under a name. */
    public static void register(String name, SBComponentCacheLogic<?> logic) {
        final String key = toKey(name);
        Objects.requireNonNull(logic, "cache logic");
        bridgeCaches.put(key, logic);
    }

    /** Get a cache by name; may be null. */
    public static SBComponentCacheLogic<?> get(String name) {
        return bridgeCaches.get(toKey(name));
    }

    /** True if a cache is registered under this name. */
    public static boolean contains(String name) {
        return bridgeCaches.containsKey(toKey(name));
    }

    /** Remove a cache by name. */
    public static SBComponentCacheLogic<?> remove(String name) {
        return bridgeCaches.remove(toKey(name));
    }

    /** All registered names. */
    public static Set<String> names() {
        return Collections.unmodifiableSet(bridgeCaches.keySet());
    }

    /** Clear all locally tracked caches. */
    public static void clear() {
        bridgeCaches.clear();
    }

    /** Unmodifiable view of all locally tracked caches. */
    public static Map<String, SBComponentCacheLogic<?>> getAll() {
        return Collections.unmodifiableMap(bridgeCaches);
    }

    // --- helpers ---
    private static String toKey(String name) {
        if (name == null) throw new IllegalArgumentException("name must not be null");
        String key = name.trim().toLowerCase();
        if (key.isEmpty()) throw new IllegalArgumentException("name must not be blank");
        return key;
    }
}
