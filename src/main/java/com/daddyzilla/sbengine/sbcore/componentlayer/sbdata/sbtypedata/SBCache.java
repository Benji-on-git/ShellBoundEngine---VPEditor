/**
 * ===============================================================
 *  SBEngine - SBCache
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Acts as a cache registry for resolved SBTypeInterface instances.
 *  • Provides fast lookup of SBType logic by either:
 *      - Type name (String)
 *      - Java Class reference (Class<?>)
 *
 *  Responsibilities
 *  ----------------
 *  • Maintain concurrent maps for type resolution:
 *      - {@code nameToType}: String → SBTypeInterface
 *      - {@code classToType}: Class<?> → SBTypeInterface
 *  • Support global cache clearing with {@link #clear()}.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBCache cache = new SBCache();
 *
 *  // Register
 *  cache.nameToType.put("boolean", new SBBooleanTypeLogic(...));
 *  cache.classToType.put(Boolean.class, new SBBooleanTypeLogic(...));
 *
 *  // Lookup
 *  SBTypeInterface<?> typeByName = cache.nameToType.get("boolean");
 *  SBTypeInterface<?> typeByClass = cache.classToType.get(Boolean.class);
 *
 *  // Clear all
 *  cache.clear();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Thread-safe: uses ConcurrentHashMap for both maps.
 *  • Intended as a *data-only* container: no logic beyond storage.
 *  • Higher-level access and dynamic resolution is provided via
 *    AccessManager or cache registries (e.g., CacheListLogic).
 *
 *  Part of
 *  -------
 *  • SBType cache system.
 *  • Integrated into AccessManager and SBDynamicAdapter for
 *    type resolution and method fallback.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

public class SBCache {

    // Maps type name (String) to SBTypeInterface instance
    public final Map<String, SBTypeInterface<?>> nameToType = new ConcurrentHashMap<>();

    // Maps Java Class<?> to SBTypeInterface instance
    public final Map<Class<?>, SBTypeInterface<?>> classToType = new ConcurrentHashMap<>();

    // Clear all cached mappings
    public void clear() {
        nameToType.clear();
        classToType.clear();
    }
}
