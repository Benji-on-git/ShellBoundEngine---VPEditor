/**
 * ===============================================================
 *  SBEngine - SBCacheTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data container for SBType cache mappings.
 *  • Stores references between SBTypeInterface instances and their
 *    identifiers, enabling fast type resolution at runtime.
 *
 *  Responsibilities
 *  ----------------
 *  • Maintain two concurrent lookup maps:
 *      - {@code nameToType}: String → SBTypeInterface
 *      - {@code classToType}: Class<?> → SBTypeInterface
 *  • Provide method {@link #clear()} to reset all mappings.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBCacheTypeData cache = new SBCacheTypeData();
 *
 *  // Register a type by name and class
 *  cache.nameToType.put("boolean", booleanTypeLogic);
 *  cache.classToType.put(Boolean.class, booleanTypeLogic);
 *
 *  // Lookup
 *  SBTypeInterface<?> typeByName = cache.nameToType.get("boolean");
 *  SBTypeInterface<?> typeByClass = cache.classToType.get(Boolean.class);
 *
 *  // Clear all cache entries
 *  cache.clear();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Thread-safe: uses {@link java.util.concurrent.ConcurrentHashMap}.
 *  • Data-only container — no higher-level logic or resolution.
 *  • Intended to be wrapped by SBCacheTypeLogic (logic layer) for
 *    integration with AccessManager and registries.
 *
 *  Part of
 *  -------
 *  • SBType cache system (data layer).
 *  • Works with {@code UniversalRegistryLogic} and 
 *    {@code CacheListLogic} for dynamic resolution.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

public class SBCacheTypeData {

    public final Map<String, SBTypeInterface<?>> nameToType = new ConcurrentHashMap<>();
    public final Map<Class<?>, SBTypeInterface<?>> classToType = new ConcurrentHashMap<>();

    public void clear() {
        nameToType.clear();
        classToType.clear();
    }
}
