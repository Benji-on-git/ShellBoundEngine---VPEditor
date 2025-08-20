package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBTypeCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBTypeCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory for SBType<?> instances with integrated cache logic.
 */
public class SBTypeFactory {

    private final Map<String, SBUniversalInterface<SBTypeInterface<?>>> registry = new HashMap<>();
    private final SBTypeCacheLogic cache;

    public SBTypeFactory(SBTypeCacheData data) {
        this.cache = new SBTypeCacheLogic(data);
    }

    /**
     * Registers a new SBType factory.
     */
    public void register(String name, SBUniversalInterface<SBTypeInterface<?>> factory) {
        registry.put(name.toLowerCase(), factory);
    }

    /**
     * Retrieves or creates a cached SBType by name.
     */
    public SBTypeInterface<?> createByName(String name, Object... args) {
        String key = name.toLowerCase();
        if (cache.contains(key)) {
            return cache.get(key);
        }

        SBUniversalInterface<SBTypeInterface<?>> factory = registry.get(key);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown SBType name: " + name);
        }

        SBTypeInterface<?> instance = factory.create(args);
        cache.put(key, instance);
        return instance;
    }

    /**
     * Utility: clear entire cache.
     */
    public void clearCache() {
        cache.clear();
    }

    public boolean isCached(String name) {
        return cache.contains(name.toLowerCase());
    }

    public void removeFromCache(String name) {
        cache.remove(name.toLowerCase());
    }

    public SBTypeCacheLogic getCacheLogic() {
        return cache;
    }
}
