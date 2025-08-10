package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class SBJsonCacheData {
    private final Map<String, SBJsonObjectLogic> cache = new ConcurrentHashMap<>();

    public Map<String, SBJsonObjectLogic> getCache() {
        return cache;
    }
}
