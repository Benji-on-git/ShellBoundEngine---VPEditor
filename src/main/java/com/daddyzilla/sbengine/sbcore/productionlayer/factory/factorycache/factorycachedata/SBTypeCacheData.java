package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBTypeInterface;

public class SBTypeCacheData {
    private final Map<String, SBTypeInterface<?>> cache = new ConcurrentHashMap<>();

    public Map<String, SBTypeInterface<?>> getCache() {
        return cache;
    }
}
