/**
 * ============================================================
 *  SBEngine - PersistentCacheLogic<T>
 * ------------------------------------------------------------
 *  Layer: Component (Logic) — Cache Contract
 *
 *  Purpose:
 *   • Defines the engine-facing contract for a persistent, key→value cache.
 *   • Extends {@link PersistentInterface} for generic persistence semantics,
 *     and adds higher-level operations (lookup, create, JSON import/export).
 *
 *  Responsibilities:
 *   • Manage entries by key (get/put/remove/contains/clear).
 *   • Support lazy creation via {@link #getOrCreate(String)}.
 *   • Convert from JSON element logic via {@link #fromJson(SBJsonElementLogic)}.
 *   • Enumerate keys via {@link #getAllKeys()}.
 *   • Persist to and restore from disk (file-based) with {@link #saveToFile(File)}
 *     and {@link #loadFromFile(File)}.
 *
 *  Typical Usage:
 *   • Implementations wrap a data store (in-memory map, DB, etc.)
 *     and a persistence format (JSON, binary, custom).
 *   • Wrapped by {@code SBComponentCacheData<T>} and exposed to plugins
 *     via {@code SBComponentCacheLogic<T>} and {@code BridgeCacheLogic}.
 *
 *  Threading:
 *   • This is a contract only; thread-safety is implementation-defined.
 *     If used across threads, implementations should synchronize internally.
 *
 *  Type Parameters:
 *   • <T> The cache’s value type (e.g., SBConfigLogic, SBJsonObjectLogic).
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.cachelogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;

import java.util.Set;
import java.io.File;

public interface PersistentCacheLogic<T> extends PersistentInterface<T> {

    /** 
     * Lookup a value by key.
     * @param key non-null key identifier
     * @return the value for the key, or {@code null} if absent
     */
    T get(String key);

    /**
     * Insert or replace a value by key.
     * @param key non-null key identifier
     * @param value value to store (may be null if implementation allows)
     */
    void put(String key, T value);

    /**
     * Remove an entry by key if present.
     * @param key non-null key identifier
     */
    void remove(String key);

    /**
     * Remove all entries from the cache.
     */
    void clear();

    /**
     * Check if a key is present.
     * @param key non-null key identifier
     * @return true if the cache contains an entry for {@code key}
     */
    boolean contains(String key);

    /**
     * Get an existing value or create and register a new one if missing.
     * The creation strategy is implementation-defined (e.g., default instance,
     * factory call, lazy loader).
     * @param key non-null key identifier
     * @return existing or newly-created value
     */
    T getOrCreate(String key);

    /**
     * Build or resolve a value from a JSON element.
     * Implementations decide how to interpret the JSON (schema, mapping).
     * @param json non-null JSON element logic node
     * @return the instantiated value (usually also inserted into the cache)
     */
    T fromJson(SBJsonElementLogic json);

    /**
     * @return an immutable or defensive-copy {@link Set} of all keys.
     */
    Set<String> getAllKeys();

    /**
     * Persist the entire cache to a file.
     * Implementations should define the format (JSON, binary, etc.).
     * @param file destination file (parent directories should exist)
     */
    void saveToFile(File file);

    /**
     * Load/merge cache contents from a file.
     * Implementations should document merge vs. replace semantics.
     * @param file source file (must exist and be readable)
     */
    void loadFromFile(File file);
}

