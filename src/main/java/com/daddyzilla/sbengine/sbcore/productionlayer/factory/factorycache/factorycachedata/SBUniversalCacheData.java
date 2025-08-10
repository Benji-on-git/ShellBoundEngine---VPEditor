package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SBUniversalCacheData<T> {
    private final Map<String, T> cache = new ConcurrentHashMap<>();

    public Map<String, T> getCache() {
        return cache;
    }
}
