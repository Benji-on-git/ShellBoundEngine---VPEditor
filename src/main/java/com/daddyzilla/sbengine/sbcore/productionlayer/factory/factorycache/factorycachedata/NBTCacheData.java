package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;

public class NBTCacheData {
    private final Map<String, NBTTagInterface> cache = new ConcurrentHashMap<>();

    public Map<String, NBTTagInterface> getCache() {
        return cache;
    }
}
