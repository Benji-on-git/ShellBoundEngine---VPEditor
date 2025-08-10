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
