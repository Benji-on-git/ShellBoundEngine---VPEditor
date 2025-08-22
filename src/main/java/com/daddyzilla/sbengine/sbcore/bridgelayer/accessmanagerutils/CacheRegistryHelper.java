/**
 * CacheRegistryHelper
 * ------------------------------------------------------------
 * ROLE:
 *   - Central, lightweight registry for named caches used across SBEngine.
 *   - Wraps the engine's CacheListLogic with a simple façade for
 *     register/get/list operations.
 *
 * WHAT IT DOES:
 *   - Stores caches by a string key (name) and exposes:
 *       • registerCache(name, cache)
 *       • getCache(name)
 *       • getAllCacheNames()
 *       • getAllCaches()
 *       • getCacheListLogic()   (escape hatch for advanced ops)
 *
 * WHO USES IT:
 *   - AccessManager owns one instance and delegates cache-related calls here.
 *   - Kits/initializers register caches at boot.
 *   - Systems/modules fetch shared caches by name at runtime.
 *
 * WHY IT EXISTS:
 *   - Avoids scattered static maps; makes cache discovery and sharing consistent.
 *   - Provides a stable point to evolve cache behavior without touching callers.
 *
 * THREADING:
 *   - Defers to CacheListLogic. If caches are accessed across threads, ensure
 *     the individual PersistentInterface implementations are thread-safe.
 *
 * DESIGN NOTES:
 *   - This helper does not enforce eviction or lifecycle; each cache is responsible
 *     for its own semantics (LRU, TTL, persistence, etc.).
 *   - Names are unique keys within this registry; re-registering overwrites.
 *
 * EXAMPLE:
 *   // A simple cache type
 *   final class SpriteCache implements PersistentInterface<SpriteCache> {
 *       // implement persistence API as needed...
 *   }
 *
 *   // Register at bootstrap
 *   CacheRegistryHelper caches = new CacheRegistryHelper();
 *   caches.registerCache("sprites", new SpriteCache());
 *
 *   // Retrieve later
 *   SpriteCache sc = (SpriteCache) caches.getCache("sprites");
 */

 package com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.CacheListData;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic.CacheListLogic;

import java.util.Collection;
import java.util.Set;

public final class CacheRegistryHelper {
    private final CacheListLogic cacheListLogic = new CacheListLogic(new CacheListData());

    /** Register or replace a cache by name. */
    public void registerCache(String name, PersistentInterface<?> cache) {
        cacheListLogic.register(name, cache);
    }

    /** Retrieve a cache by name (may return null if not present). */
    public PersistentInterface<?> getCache(String name) {
        return cacheListLogic.get(name);
    }

    /** All registered cache names. */
    public Set<String> getAllCacheNames() {
        return cacheListLogic.getAllNames();
    }

    /** Snapshot of all registered caches. */
    public Collection<PersistentInterface<?>> getAllCaches() {
        return cacheListLogic.getAllCaches();
    }

    /** Escape hatch: access underlying logic for advanced operations. */
    public CacheListLogic getCacheListLogic() {
        return cacheListLogic;
    }
}
