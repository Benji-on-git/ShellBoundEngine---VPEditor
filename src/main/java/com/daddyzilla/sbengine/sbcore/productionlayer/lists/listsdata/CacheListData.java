package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata;

import com.daddyzilla.sbengine.sbcore.componentlayer.universal.data.UniversalRegistryData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;

import java.util.HashMap;
import java.util.Map;

public class CacheListData extends UniversalRegistryData<PersistentInterface<?>> {

    // This map is for storing live cache instances (not factories)
    private final Map<String, PersistentInterface<?>> nameToCache = new HashMap<>();

    public Map<String, PersistentInterface<?>> getNameToCache() {
        return nameToCache;
    }
}
