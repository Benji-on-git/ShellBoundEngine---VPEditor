package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface;

public interface SBCacheInterface<T> {
    T get(String key);
    void put(String key, T value);
    void remove(String key);
    void clear();
    boolean contains(String key);
}
