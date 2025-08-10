package com.daddyzilla.sbengine.sbcore.bridgelayer;

import com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachelogic.SBComponentCacheLogic;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Final bridge layer cache for exposing complete plugin-facing cache solutions.
 * Stores fully wrapped SBComponentCacheLogic instances (object + methods).
 */
public class BridgeCacheLogic {

    private static final Map<String, SBComponentCacheLogic<?>> bridgeCaches = new ConcurrentHashMap<>();

    public static void register(String name, SBComponentCacheLogic<?> logic) {
        bridgeCaches.put(name.toLowerCase(), logic);
    }

    public static SBComponentCacheLogic<?> get(String name) {
        return bridgeCaches.get(name.toLowerCase());
    }

    public static boolean contains(String name) {
        return bridgeCaches.containsKey(name.toLowerCase());
    }

    public static void clear() {
        bridgeCaches.clear();
    }

    public static Map<String, SBComponentCacheLogic<?>> getAll() {
        return bridgeCaches;
    }
}
