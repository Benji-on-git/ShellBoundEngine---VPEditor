package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBCacheInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBUniversalCacheData;

public class SBUniversalCacheLogic<T> implements SBCacheInterface<T> {

    private final SBUniversalCacheData<T> data;

    public SBUniversalCacheLogic(SBUniversalCacheData<T> data) {
        this.data = data;
    }

    @Override
    public T get(String key) {
        return data.getCache().get(key.toLowerCase());
    }

    @Override
    public void put(String key, T value) {
        data.getCache().put(key.toLowerCase(), value);
    }

    @Override
    public void remove(String key) {
        data.getCache().remove(key.toLowerCase());
    }

    @Override
    public void clear() {
        data.getCache().clear();
    }

    @Override
    public boolean contains(String key) {
        return data.getCache().containsKey(key.toLowerCase());
    }

    public SBUniversalCacheData<T> getData() {
        return data;
    }
}
