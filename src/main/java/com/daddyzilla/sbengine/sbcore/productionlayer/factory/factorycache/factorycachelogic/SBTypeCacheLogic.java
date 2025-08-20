package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBTypeCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.File;

public class SBTypeCacheLogic implements PersistentInterface<SBTypeInterface<?>> {

    private final SBTypeCacheData data;

    public SBTypeCacheLogic(SBTypeCacheData data) {
        this.data = data;
    }

    @Override
    public SBTypeInterface<?> get(String key) {
        return data.getCache().get(key.toLowerCase());
    }

    @Override
    public void put(String key, SBTypeInterface<?> value) {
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

    @Override
    public void saveToFile(File file) {
        // Optional: implement if needed, else leave empty or throw UnsupportedOperationException
    }

    @Override
    public void loadFromFile(File file) {
        // Optional: implement if needed, else leave empty or throw UnsupportedOperationException
    }

    @Override
    public PersistentInterface<SBTypeInterface<?>> getData() {
        throw new UnsupportedOperationException("SBTypeCacheData does not implement PersistentInterface");
    }
}
