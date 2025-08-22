/**
 * ============================================================
 *  SBEngine - SBComponentCacheLogic<T>
 * ------------------------------------------------------------
 *  Layer: Component (logic wrapper)
 *
 *  Purpose:
 *   • Wraps {@link SBComponentCacheData} and exposes its
 *     {@link PersistentCacheLogic} functionality in a safe,
 *     plugin-facing way.
 *   • Adds dynamic invocation support via {@link SBMethodResolver}.
 *
 *  Responsibilities:
 *   • Resolve and manage cached objects by key.
 *   • Provide fallbacks like {@link #resolveOrCreate(String)}.
 *   • Convert from JSON via {@link #resolveFromJson}.
 *   • Expose cache contents ({@link #getAllKeys()}, {@link #contains}).
 *   • Handle mutation ({@link #remove}, {@link #clear}).
 *   • Surface the raw {@link PersistentInterface} when needed.
 *
 *  Type Parameters:
 *   • <T> The type of object handled by this cache
 *         (e.g., SBConfigLogic, SBJsonObjectLogic, SBTypeInterface, NBTTagInterface).
 *
 *  Bridge Role:
 *   • Constructed with a {@link SBComponentCacheData} instance.
 *   • Registered through {@link com.daddyzilla.sbengine.sbcore.bridgelayer.BridgeCacheLogic}.
 *   • Auto-wired into {@link com.daddyzilla.sbengine.sbcore.accesspoint.AccessManager}
 *     for global access and typed slots.
 *
 *  Method Resolver Integration:
 *   • Implements {@link SBMethodResolver}, making its core operations
 *     dynamically invocable by name (resolve, resolveOrCreate, etc.).
 *   • Enables plugin developers to call cache methods dynamically without
 *     static type knowledge.
 *
 *  Notes:
 *   • This class represents the "logic" side of the cache in the
 *     data/logic separation pattern. Raw storage is in
 *     {@link SBComponentCacheData}.
 *   • Exception safety: null keys are gracefully handled by resolve/contains.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachedata.SBComponentCacheData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.cachelogic.PersistentCacheLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;

import java.util.*;

public class SBComponentCacheLogic<T> implements SBMethodResolver {

    private final SBComponentCacheData<T> data;

    public SBComponentCacheLogic(SBComponentCacheData<T> data) {
        this.data = data;
    }

    public T resolve(String key) {
        if (key == null) return null;
        return getCache().get(key);
    }

    public T resolveOrCreate(String key) {
        if (key == null) return null;
        return getCache().getOrCreate(key);
    }

    public T resolveFromJson(SBJsonElementLogic json) {
        return getCache().fromJson(json);
    }

    public Set<String> getAllKeys() {
        return getCache().getAllKeys();
    }

    public boolean contains(String key) {
        if (key == null) return false;
        return getCache().contains(key);
    }

    public void remove(String key) {
        if (key != null) {
            getCache().remove(key);
        }
    }

    public void clear() {
        getCache().clear();
    }

    public PersistentInterface<T> getRawCache() {
        return getCache().getData();
    }

    public Optional<T> tryResolve(String key) {
        return Optional.ofNullable(resolve(key));
    }

    private PersistentCacheLogic<T> getCache() {
        return data.getCache();
    }

    // --- SBMethodResolver implementation ---
    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        switch (methodName.toLowerCase()) {
            case "resolve":
                return resolve((String) args.get("key"));
            case "resolveorcreate":
                return resolveOrCreate((String) args.get("key"));
            case "resolvefromjson":
                return resolveFromJson((SBJsonElementLogic) args.get("json"));
            case "getallkeys":
                return getAllKeys();
            case "contains":
                return contains((String) args.get("key"));
            case "remove":
                remove((String) args.get("key"));
                return null;
            case "clear":
                clear();
                return null;
            default:
                throw new UnsupportedOperationException("Unknown method: " + methodName);
        }
    }

    @Override
    public Set<String> getAvailableMethods() {
        return new HashSet<>(Arrays.asList(
            "resolve",
            "resolveOrCreate",
            "resolveFromJson",
            "getAllKeys",
            "contains",
            "remove",
            "clear"
        ));
    }
}
