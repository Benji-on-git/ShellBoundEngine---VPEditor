/**
 * ============================================================
 *  SBEngine - SBComponentCacheData<T>
 * ------------------------------------------------------------
 *  Layer: Component (data holder)
 *
 *  Purpose:
 *   • Generic wrapper around a {@link PersistentCacheLogic} instance.
 *   • Encapsulates cache logic in a data-facing container so it can
 *     be passed through component/bridge layers without leaking
 *     implementation details.
 *
 *  Responsibilities:
 *   • Hold a reference to the engine-facing cache logic.
 *   • Provide typed access via {@link #getCache()}.
 *
 *  Type Parameters:
 *   • <T> The type of component handled by the wrapped cache
 *         (e.g., SBConfigLogic, SBJsonObjectLogic, SBTypeInterface, NBTTagInterface).
 *
 *  Usage:
 *   • Constructed during cache initialization:
 *
 *       SBConfigCacheLogic logic = new SBConfigCacheLogic(...);
 *       SBComponentCacheData<SBConfigLogic> data =
 *           new SBComponentCacheData<>(logic);
 *
 *   • Wrapped again into {@code SBComponentCacheLogic<T>} for
 *     plugin-facing registration in {@code BridgeCacheLogic}.
 *
 *  Notes:
 *   • This class is intentionally minimal; it represents the
 *     "data" side of the cache in the data/logic separation pattern.
 *   • Logic (methods, persistence, etc.) lives in
 *     {@link com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachelogic.SBComponentCacheLogic}.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachedata;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.cachelogic.PersistentCacheLogic;

public class SBComponentCacheData<T> {

    private final PersistentCacheLogic<T> cache;

    public SBComponentCacheData(PersistentCacheLogic<T> cache) {
        this.cache = cache;
    }

    public PersistentCacheLogic<T> getCache() {
        return cache;
    }
}
