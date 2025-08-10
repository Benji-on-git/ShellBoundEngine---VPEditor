package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SBConfigCacheData {
    private final Map<String, SBConfigLogic> cache = new ConcurrentHashMap<>();

    public Map<String, SBConfigLogic> getCache() {
        return cache;
    }
}
